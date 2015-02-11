package com.ollieapps.rulesengine.rulesengine.libraries;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ollieapps.rulesengine.rulesengine.database.reSQLh;
import com.ollieapps.rulesengine.rulesengine.internal.Action;

import java.util.ArrayList;

/**
 * Created by Oliver on 06/11/2014.
 */
public class RuleDecoder {
    public boolean isValid;
    private ArrayList<Action> actions;
    private ArrayList<String> actionHandlers;

    //todo validate goto and timeout

    public RuleDecoder(Context context){
        actions = new ArrayList<Action>();
        isValid=true;
        actionHandlers = getActionHandlers(context);
    }


    public void decode(String actionStatement) {
        actionStatement = actionStatement.trim();
        if (actionStatement.matches("^BEGIN .+ END$")){
            actionStatement = actionStatement.substring(5,actionStatement.length()-3);
            String[] actionStatements = actionStatement.split(":");
            for (String subActionStatement : actionStatements) {
                decode(subActionStatement);
            }
        } else {
            if (actionStatement.matches("^\\S+(\\s\\S+){1,2}$")){
                String[] sections = actionStatement.split(" ");
                for (int i = 0; i<sections.length;i++){
                    sections[i]=sections[i].trim();
                }
                if (actionHandlers.contains(sections[0])){
                    if (sections.length == 3){
                        if (sections[0].equals("EVENT")) {
                            if (sections[1].matches("^\".+\"$")
                                    && sections[2].matches("^\".+\"$")) {
                                sections[1]=sections[1].substring(1,sections[1].length()-1);
                                sections[2]=sections[2].substring(1, sections[2].length() - 1);
                                actions.add(new Action("EVENT",sections[1],sections[2]));
                            } else {
                                isValid = false;
                            }
                        } else {
                            isValid=false;
                        }
                    } else if (sections.length==2){
                        if (sections[0].equals("TIMEOUT")) {
                            if (sections[1].matches("^\\d+$")){
                                actions.add(new Action("TIMEOUT",sections[1],null));
                            } else {
                                isValid=false;
                            }
                        } else {
                            if (sections[1].matches("^\".+\"$")) {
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

    public static ArrayList<String> getActionHandlers(Context context) {
        reSQLh dbHelper = new reSQLh(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor result = db.query(reSQLh.TABLE_ACTIONHANDLERS,
                new String[]{reSQLh.COLUMN_ACTIONHANDLER_NAME},
                null,null,null,null,null);
        result.moveToFirst();
        ArrayList<String> actionHandlers = new ArrayList<String>(result.getCount());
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

    public ArrayList<Action> getActions() {
        return actions;
    }
}
