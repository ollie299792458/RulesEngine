package com.ollieapps.rulesengine.rulesengine.libraries;

import android.content.Context;
import android.util.Log;

import com.ollieapps.rulesengine.rulesengine.ReConfig;
import com.ollieapps.rulesengine.rulesengine.constants.Constants;
import com.ollieapps.rulesengine.rulesengine.constants.Status;
import com.ollieapps.rulesengine.rulesengine.handles.StateHandle;
import com.ollieapps.rulesengine.rulesengine.handles.StateMachineHandle;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Oliver Black
 *
 * Library used by the Rules Engine to decode script files, rather limited in
 * its script file debugging ability (says yes, or no, doesn't point to
 * where the error is). Makes use of ReConfig to add state machines.
 * <p>
 * Please note that the private decoding methods all assume the string passed to them
 * to be valid, so will crash if it isn't
 */
public class ScriptDecoder {

    private final Context context;

    /**
     * location of the script file to be decoded
     */
    private final String fileName;

    /**
     * Global variable for storing the contents of the script file
     */
    private String script;
    public String scriptTitle;
    public String scriptVersion;

    /**
     * List of action handlers, generated using {@link RuleDecoder#getActionHandlers(android.content.Context)}
     */
    private ArrayList<String> actionHandlers;

    public ScriptDecoder(String fileName, Context context) {
        this.fileName = fileName;
        this.context = context;
    }

    /**
     * Method that handles the decoding of the script file, it starts removing the comments from
     * the script file, it then generates a massive regex to check the whole script is valid, it
     * then works through the script decoding it.
     * @return
     */
    public Status decode() {
        //Puts the contents of the file at fileName into the global variable script, and gets the
        //status of the file read operation
        Status result = getFile();
        if (Status.RE_STATUS_FILE_READ_ERROR==result){
            return result;
        } else {
            script = script.trim();
            //removes all comments: lines that start with a '#'
            script = script.replaceAll("#.*?\n","");

            //gets a list of action handlers
            actionHandlers = RuleDecoder.getActionHandlers(context);
            //get a regex representing all possible action handlers
            String aHR = getActionHandlersRegex(actionHandlers);

            //adds BEGIN [action:]* END style actions to the regex
            ahRegex ="((\\s*("+aHR + ")\\s*)|" +
                    "(\\s*BEGIN\\s*" +
                        "(\\s*("+aHR + ")\\s*:\\s*)*" +
                    "END))";

            //adds the ON "event-name" action-statement, to the regex
            onRegex = "\\s*(ON\\s*\".+?\"" +
                    ahRegex +"\\s*)";

            //adds the state part (STATE "state-name" onRegex) to the regex, and the
            //star after onRegex allows for multiple onRegex's
            stateRegex = "\\s*(STATE\\s*\".+?\"" +
                    onRegex+"*\\s*)";

            //adds the state machine part, similar method as above
            stateMachineRegex="(MACHINE\\s*\".+?\"" +
                    stateRegex+"*\\s*)";

            //finally adds the title and version parts, and a star to allow 0 or more state
            //machines, and then checks the entire script
            if (script.matches(
                    titleRegex +
                    versionRegex +
                    stateMachineRegex+
                    "*$"
            )) {
                //if successful, gets the title of the script
                getTitle(script);
                //then deletes the title tag
                script=removeTitle(script);
                //then gets the version, and deletes the version tag
                getVersion(script);
                script=removeVersion(script);
                //it then decodes all the state machines
                handleStateMachines(script);

                //informs the user of success...
                Log.i(Constants.RE_TAG,"Script accepted: "+fileName);
                return Status.RE_STATUS_OK;
            } else {
                //...or failure (if it failed to meet the standards of the massive regex
                Log.e(Constants.RE_TAG,"Bad script: "+fileName);
                return Status.RE_STATUS_BAD_SCRIPT_COMMAND;
            }
        }
    }

    //list of regex fields, used by different methods, so global
    private static String titleRegex = "^\\s*TITLE\\s*\".+?\"\\s*";
    private static String versionRegex = "\\s*VERSION\\s*\".+?\"\\s*";
    private static String stateMachineRegex;
    private static String stateRegex;
    private static String onRegex;
    private static String ahRegex;
    private static String stateMachineNameRegex = "^\\s*MACHINE\\s*\".+?\"";
    private static String stateNameRegex = "^\\s*STATE\\s*\".+?\"";
    private static String eventNameRegex ="^\\s*ON\\s*\".+?\"";


    /**
     * Finds all the state machines in the script, and passes them on individually to be decoded
     * by {@link #handleStateMachine(String)}
     * @param script the script in which state machines are to be found, already shown to contain
     *               valid state machines
     */
    private void handleStateMachines(String script) {
        //gets a pattern that matches a state machine, using part of the regex from earlier
        Pattern stateMachinePattern = Pattern.compile(stateMachineRegex);
        Matcher stateMachineMatcher = stateMachinePattern.matcher(script);
        //finds all instances of that pattern (repeat while you can still find another match) and
        while(stateMachineMatcher.find()){
            //decodes them one by one
            handleStateMachine(stateMachineMatcher.group());
        }
    }

    /**
     * Decodes a state machine, generating a state machine handle,
     * then removes the state machine tag and passes the rest on to be
     * decoded by {@link #handleStates(String, StateMachineHandle)}
     * @param script to be decoded, assumed to contain one state machine
     */
    private void handleStateMachine(String script) {
        //gets the name of the state machine, and
        String stateMachineName = getStateMachineName(script);
        //deletes the state machine tag
        script = removeStateMachineName(script);

        ReConfig reConfig= new ReConfig(context);
        StateMachineHandle stateMachineHandle = new StateMachineHandle();
        //creates a new state machine in the Rules Engine, doesn't check return value
        //as the result will be logged (for the user to see,
        // but could be an idea to implement Status pass ups
        //in this class (this applies to all future ReConfig calls as well)
        reConfig.reCreateStateMachine(stateMachineName,stateMachineHandle,context);
        //passes on the remains of the script, containing the state machines states
        handleStates(script,stateMachineHandle);
    }

    /**
     * Splits the string of states up into individual states, and passes each result on to
     * {@link #handleState(String, StateMachineHandle, boolean)}. It does this in a similar method
     * to {@link #handleStateMachines(String)}.
     * @param script script containing states
     * @param stateMachineHandle handle of containing statemachine
     */
    private void handleStates(String script, StateMachineHandle stateMachineHandle) {
        Pattern statePattern = Pattern.compile(stateRegex);
        Matcher stateMatcher = statePattern.matcher(script);
        //lets the next method know if it is the first state, as the first state in each
        //state machine is its initial state, allowing it to set it as such
        boolean firstState = true;
        while(stateMatcher.find()){
            handleState(stateMatcher.group(),stateMachineHandle, firstState);
            //stops the next state (and all other ones) also being made initial state
            firstState=false;
        }
    }

    /**
     * Takes the state, gets the state name and adds it to the rules engine, then removes
     * the state tag and passes the 'on' statements on to {@link #handleActions(String, StateHandle, StateMachineHandle)}.
     * It does this in a similar method to {@link #handleStateMachine(String)}.
     * @param script the script containing a state
     * @param stateMachineHandle handle of containing statemachine
     * @param firstState whether state being decoded is the first state in the state machine
     */
    private void handleState(String script, StateMachineHandle stateMachineHandle,boolean firstState) {
        String stateName = getStateName(script);
        script = removeStateName(script);
        ReConfig reConfig = new ReConfig(context);
        StateHandle stateHandle = new StateHandle();
        //adds the state to the state machine with the handle specified
        reConfig.reAddState(stateName,stateMachineHandle,stateHandle,context);
        if (firstState){
            //if the state is the first state, set it as the initial state
            reConfig.reSetInitialState(stateHandle,stateMachineHandle,context);
        }
        handleActions(script, stateHandle, stateMachineHandle);
    }

    /**
     * Takes the string of 'on' statements and splits them up, passing the individual statements
     * on to {@link #handleActions(String, StateHandle, StateMachineHandle)}. Uses a similar method
     * to {@link #handleStateMachines(String)}
     * @param script script containing 'on' statements
     * @param stateHandle handle of containing state
     * @param stateMachineHandle handle of containing statemachine
     */
    private void handleActions(String script, StateHandle stateHandle, StateMachineHandle stateMachineHandle) {
        Pattern actionPattern = Pattern.compile(onRegex);
        Matcher actionMatcher = actionPattern.matcher(script);
        while (actionMatcher.find()){
            handleAction(actionMatcher.group(),stateHandle,stateMachineHandle);
        }
    }

    /**
     * Takes the individual 'on' statements, saves then removes the event names, and adds the
     * resulting event and action statement (as that is all that is left) to the rules engine
     * @param script script containing an 'on' statement
     * @param stateHandle handle of containing state
     * @param stateMachineHandle handle of containing statemachine
     */
    private void handleAction(String script, StateHandle stateHandle, StateMachineHandle stateMachineHandle) {
        String eventName = getEventName(script);
        script = removeEventName(script);
        ReConfig reConfig = new ReConfig(context);
        reConfig.reAddRule(eventName,script,stateHandle,stateMachineHandle,context);
    }

    /**
     * Removes the 'on' tag (ON "event-name")
     * @param script script containing 'on' tag at front
     * @return script without 'on' tag
     */
    private String removeEventName(String script) {
        return script.replaceAll(eventNameRegex,"");
    }

    /**
     * Gets the event name from the script
     * @param script script containing 'on' statement
     * @return event name from script
     */
    private String getEventName(String script) {
        //get the entire 'on' tag (without the action statement) from the script
        Pattern eventNamePattern = Pattern.compile(eventNameRegex);
        Matcher eventNameMatcher = eventNamePattern.matcher(script);
        String eventNameStatement = "";
        while (eventNameMatcher.find()){
            eventNameStatement=eventNameMatcher.group();
        }
        //then remove the ON and the quotes, leaving the event name
        eventNameStatement=eventNameStatement.trim();
        eventNameStatement=eventNameStatement.replaceAll("^ON\\s*\"", "");
        eventNameStatement=eventNameStatement.replaceAll("\"$","");
        return eventNameStatement;
    }

    /**
     * Removes the state tag
     * @param script script with state tag at front
     * @return script without on tag
     */
    private String removeStateName(String script) {
        return script.replaceAll(stateNameRegex,"");
    }

    /**
     * Gets state name from the script
     * @param script script with state tag at front
     * @return state name
     */
    private String getStateName(String script) {
        //get the entire state tag (without 'on' statements) from the script
        Pattern stateNamePattern = Pattern.compile(stateNameRegex);
        Matcher stateNameMatcher = stateNamePattern.matcher(script);
        String stateNameStatement = "";
        while (stateNameMatcher.find()){
            stateNameStatement=stateNameMatcher.group();
        }
        //then remove the STATE and quotes, leaving the state name
        stateNameStatement=stateNameStatement.trim();
        stateNameStatement=stateNameStatement.replaceAll("^STATE\\s*\"","");
        stateNameStatement=stateNameStatement.replaceAll("\"$","");
        return stateNameStatement;
    }

    /**
     * Removes the state machine tag
     * @param script script with state machine tag at front
     * @return script without state machine tag at front
     */
    private String removeStateMachineName(String script) {
        return script.replaceAll(stateMachineNameRegex,"");
    }

    /**
     * Gets state machine name from the script
     * @param script script with state machine tag at front
     * @return state machine name
     */
    private String getStateMachineName(String script) {
        //get whole state machine tag (without state statements)
        Pattern stateMachineNamePattern = Pattern.compile(stateMachineNameRegex);
        Matcher stateMachineNameMatcher = stateMachineNamePattern.matcher(script);
        String stateMachineNameStatement="";
        while (stateMachineNameMatcher.find()) {
            stateMachineNameStatement=stateMachineNameMatcher.group();
        }
        //then remove the MACHINE and quotes, leaving just the state machine name
        stateMachineNameStatement=stateMachineNameStatement.trim();
        stateMachineNameStatement=stateMachineNameStatement.replaceAll("^MACHINE\\s*\"","");
        stateMachineNameStatement=stateMachineNameStatement.replaceAll("\"$","");
        return stateMachineNameStatement;
    }

    /**
     * Gets version from script
     * @param script script with version tag at front
     */
    private void getVersion(String script) {
        //get whole version tag
        Pattern versionPattern = Pattern.compile("^"+versionRegex);
        Matcher versionMatcher = versionPattern.matcher(script);
        String versionStatement = "";
        while (versionMatcher.find()){
            versionStatement = versionMatcher.group();
        }
        //remove VERSION and quotes, leaving the version, and assign it to the global version
        //variable
        versionStatement=versionStatement.trim();
        versionStatement=versionStatement.replaceAll("^VERSION\\s*\"","");
        versionStatement=versionStatement.replaceAll("\"$","");
        scriptVersion=versionStatement;
    }


    /**
     * Gets title of script
     * @param script script with title tag at front
     */
    private void getTitle(String script) {
        //get whole title tag
        Pattern titlePattern = Pattern.compile(titleRegex);
        Matcher titleMatcher = titlePattern.matcher(script);
        String titleStatement = "";
        while (titleMatcher.find()){
            titleStatement = titleMatcher.group();
        }
        //remove TITLE and quotes, leaving the title, and assign it to the global title variable
        titleStatement=titleStatement.trim();
        titleStatement=titleStatement.replaceAll("^TITLE\\s*\"","");
        titleStatement=titleStatement.replaceAll("\"$","");
        scriptTitle=titleStatement;
    }

    /**
     * Removes the title tag
     * @param input script with title tag at front
     * @return script without title tag
     */
    private String removeTitle(String input) {
        return input.replaceAll(titleRegex,"");
    }

    /**
     * Removes the version tag
     * @param input script with version tag at front
     * @return script without version tag
     */
    private String removeVersion(String input) {
        return input.replaceAll("^"+versionRegex,"");
    }

    /**
     * Converts a list of action handlers into regex that matches any action handler
     * @param actionHandlers list of action handlers
     * @return action handler regex that matches any action handler from list given
     */
    private String getActionHandlersRegex(ArrayList<String> actionHandlers) {
        String result = "";
        //get the regex matching for each action handler
        ArrayList<String> bracketContents = getBracketContents(actionHandlers);
        //add them all together into a big 'or' regex ('|' is or)
        for (int i =0;i<bracketContents.size()-2;i++){
            result=result+"("+bracketContents.get(i)+")|";
        }
        result=result+"("+bracketContents.get(bracketContents.size()-1)+")";
        return result;
    }

    /**
     * Converst a list of action handlers into a list of regex's that match each action handler
     * @param actionHandlers list of action handlers
     * @return list of action handler regex's that matches each action handler
     */
    private ArrayList<String> getBracketContents(ArrayList<String> actionHandlers) {
        ArrayList<String> bracketContents = new ArrayList<>();
        //iterate through all the action handlers
        for (int i =0;i<actionHandlers.size();i++){
            if (actionHandlers.get(i).equals(Constants.TIMEOUT)){
                //if the action handler is TIMEOUT, make the regex match "TIMEOUT digits"
                //e.g. TIMEOUT 10
                bracketContents.add(actionHandlers.get(i).trim() + "\\s*\\d+");
            } else {
                if (actionHandlers.get(i).equals(Constants.EVENT)){
                    //if the action handler is EVENT, add two quoted fields, one for the event-name
                    //and the other for source (optional)
                    bracketContents.add(actionHandlers.get(i).trim()+"\\s*(\".+?\"){1,2}");
                } else {
                    //else add one quoted field, as all other action handlers fit this
                    bracketContents.add(actionHandlers.get(i).trim() + "\\s*\".+?\"");
                }
            }
        }
        return bracketContents;
    }

    /**
     * Gets the contents of the file at {@link #fileName} and places it in {@link #script}
     * @return the status of the file read, <code>RE_STATUS_OK</code> if successful,
     * <code>RE_STATUS_FILE_READ_ERROR</code> on failure.
     */
    private Status getFile() {
        StringBuilder text = new StringBuilder();
        try {
            //attempt to get the file using context supplied by user
            File directory = context.getFilesDir();
            File scriptFile = new File(directory,fileName);

            //attempt to read the file
            BufferedReader br = new BufferedReader(new FileReader(scriptFile));
            String line;
            while ((line = br.readLine()) != null) {
                //append the file line by line (adding new line characters so comments can be
                //removed
                text.append(line);
                text.append('\n');
            }
            br.close() ;
            //store the file contents in script
            script = text.toString();
            return Status.RE_STATUS_OK;
        }catch (IOException e) {
            //log the error in the event to failure
            Log.e(Constants.FILEREADER_TAG, e.toString());
            return Status.RE_STATUS_FILE_READ_ERROR;
        }
    }
}
