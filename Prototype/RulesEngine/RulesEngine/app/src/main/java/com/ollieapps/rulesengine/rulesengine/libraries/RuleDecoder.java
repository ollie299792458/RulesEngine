package com.ollieapps.rulesengine.rulesengine.libraries;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ollieapps.rulesengine.rulesengine.database.reSQLh;
import com.ollieapps.rulesengine.rulesengine.constants.Constants;
import com.ollieapps.rulesengine.rulesengine.internal.Action;

import java.util.ArrayList;

/**
 * @author Oliver Black
 *
 * Library used by the Rules Engine to convert action statements into action objects.
 * Please note that the list of actions persists across {@link #decode(String)}
 * calls, and must be reset by reinstantiating the object.
 * <p>
 * Currently has limited rule debuggin facilities, however, it would be relatively
 * simple to improve them, by adjusting the setting of <code>isValid</code> to false
 * to involve changing other variables which more specifically define the problem.
 */
public class RuleDecoder {
    public boolean isValid;
    private ArrayList<Action> actions;
    private ArrayList<String> actionHandlers;

    /**
     * Constructor, called to reset the list of actions
     * @param context the context of the users application, used to open the database
     */
    public RuleDecoder(Context context){
        actions = new ArrayList<Action>();
        isValid=true;
        actionHandlers = getActionHandlers(context);
    }

    /**
     * Method that decodes an action statement and places the result in {@link #actions},
     * to be accessed by the Rules Engine using {@link #getActions()}
     * @param actionStatement the action statement to be decoded
     */
    public void decode(String actionStatement) {
        isValid=true;
        actionStatement = actionStatement.trim();

        //if the action statement is of the BEGIN [action:]* END form then...
        if (actionStatement.matches("^BEGIN\\s*.+:\\s*END$")){
            actionStatement = actionStatement.replaceAll("^BEGIN","");
            actionStatement = actionStatement.replaceAll(":\\s*END$","");
            String[] actionStatements = actionStatement.split(":");

            //...call the decode method on each individual action, this also
            //allows for the handling of nested BEGIN [action:]* END
            for (String subActionStatement : actionStatements) {
                decode(subActionStatement);
            }
        } else {
            //if the action statement is a single action statement and
            //is of the form:
            //"asdf asdf" or "asdf asdf asdf"
            // (where 'asdf' represents non-whitespace characters)
            // , then proceed
            if (actionStatement.matches("^\\S+(\\s+\\S+){1,2}$")){
                //split the action statement into "asdf", "asdf" or "asdf","asdf","asdf"
                String[] sections = actionStatement.split(" ");
                for (int i = 0; i<sections.length;i++){
                    //remove extra whitespace (i.e. if the action statement was double spaced
                    sections[i]=sections[i].trim();
                }
                //if the first set of non-whitespace characters is a valid action handler,
                // then proceed
                if (actionHandlers.contains(sections[0])){
                    //if there are 3 sets of non-whitespace characters (i.e. the action
                    //is of type EVENT, with "value" and "source")
                    if (sections.length == 3){
                        if (sections[0].equals(Constants.EVENT)) {
                            //if both the second and third sets of non-whitespace characters
                            //are made up of more than one non-whitespace character surrounded
                            //by quotes, then proceed
                            if (sections[1].matches("^\".+\"$")
                                    && sections[2].matches("^\".+\"$")) {
                                //cut the quotes off
                                sections[1]=sections[1].substring(1,sections[1].length()-1);
                                sections[2]=sections[2].substring(1, sections[2].length() - 1);
                                //add a new action to the list of actions, of type event
                                //with value and source being sets two and three respectively
                                actions.add(new Action(Constants.EVENT,sections[1],sections[2]));
                            } else {
                                isValid = false;
                            }
                        } else {
                            isValid=false;
                        }
                    } else if (sections.length==2){
                        //if the action handler is TIMEOUT
                        if (sections[0].equals(Constants.TIMEOUT)) {
                            //and the second set of non-whitespace characters are all digits
                            if (sections[1].matches("^\\d+$")){
                                // then add a new action of type timeout, with length: set 2
                                actions.add(new Action(Constants.TIMEOUT,sections[1],null));
                            } else {
                                isValid=false;
                            }
                        } else {
                            //all other action handlers have a second set that is surrounded by
                            //quotes, this checks for that
                            if (sections[1].matches("^\".+\"$")) {
                                //remove the quotes
                                sections[1]=sections[1].substring(1,sections[1].length()-1);
                                //as the action handler is correct, and the bit in quotes is just
                                //an arbitrary string, add the action to the list with action
                                //handler and value of set one and two respectively
                                actions.add(new Action(sections[0],sections[1],null));
                            } else {
                                isValid = false;
                            }
                        }
                    } else {
                        isValid = false;
                    }
                } else {
                    isValid = false;
                }
            } else {
                isValid=false;
            }
        }
    }

    /**
     * Gets a list of all the action handlers from the database, used to verify that
     * action statements have valid action handlers by {@link #decode(String)}
     * @param context the context of the users application, used to open the database
     * @return the list of action handlers as an array of strings
     */
    public static ArrayList<String> getActionHandlers(Context context) {
        //get all action handler names from the action handler table
        reSQLh dbHelper = new reSQLh(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor result = db.query(reSQLh.TABLE_ACTIONHANDLERS,
                new String[]{reSQLh.COLUMN_ACTIONHANDLER_NAME},
                null,null,null,null,null);
        result.moveToFirst();
        ArrayList<String> actionHandlers = new ArrayList<String>(result.getCount());
        //add them all to the list of action handlers
        for (int i = 0; i<result.getCount()+1;i++){
            actionHandlers.add(
                    result.getString(
                            result.getColumnIndex(
                                    reSQLh.COLUMN_ACTIONHANDLER_NAME)));
            if (i<result.getCount()-1) {
                result.moveToNext();
            }
        }
        return actionHandlers;
    }

    /**
     * Method used by the rules engine to get the actions post decoding.
     * <p>
     * By making {@link #actions} a global variable, it removes the need to
     * join lists when the {@link #decode(String)} method calls itself
     * recursively
     * @return the list of actions from all action statements decoded by this
     * instance
     */
    public ArrayList<Action> getActions() {
        return actions;
    }
}
