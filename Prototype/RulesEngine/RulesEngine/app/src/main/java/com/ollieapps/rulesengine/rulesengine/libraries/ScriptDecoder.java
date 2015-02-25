package com.ollieapps.rulesengine.rulesengine.libraries;

import android.content.Context;
import android.util.Log;

import com.ollieapps.rulesengine.rulesengine.ReConfig;
import com.ollieapps.rulesengine.rulesengine.database.DataSource;
import com.ollieapps.rulesengine.rulesengine.enumerations.Status;
import com.ollieapps.rulesengine.rulesengine.handles.StateHandle;
import com.ollieapps.rulesengine.rulesengine.handles.StateMachineHandle;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Created by Oliver on 23/12/2014.
 */
public class ScriptDecoder {

    //todo add log statements;
    private static final String FILEREADER_TAG = "RulesEngineScriptReader";
    private final Context context;
    private final String fileName;
    private String script;
    public String scriptTitle;
    public String scriptVersion;
    private ArrayList<String> actionHandlers;

    public ScriptDecoder(String fileName, Context context) {
        this.fileName = fileName;
        this.context = context;
    }
    //todo add groups and add script links
    public Status decode() {
        Status result = getFile();
        if (Status.RE_STATUS_FILE_READ_ERROR==result){
            return result;
        } else {
            script = script.trim();
            script = script.replaceAll("#.*?\n","");

            actionHandlers = RuleDecoder.getActionHandlers(context);
            String aHR = getActionHandlersRegex(actionHandlers);

            ahRegex ="((\\s*("+aHR + ")\\s*)|" +
                    "(\\s*BEGIN\\s*" +
                        "(\\s*("+aHR + ")\\s*:\\s*)*" +
                    "END))";

            onRegex = "\\s*(ON\\s*\".+?\"" +
                    ahRegex +"*\\s*)";

            stateRegex = "\\s*(STATE\\s*\".+?\"" +
                    onRegex+"*\\s*)";

            stateMachineRegex="(MACHINE\\s*\".+?\"" +
                    stateRegex+"*\\s*)";

            if (script.matches(
                    titleRegex +
                    versionRegex +
                    stateMachineRegex+
                    "*$"
            )) {
                getTitle(script);
                script=removeTitle(script);
                getVersion(script);
                script=removeVersion(script);
                handleStateMachines(script);

                Log.i(DataSource.RE_TAG,"Script accepted: "+fileName);
                return Status.RE_STATUS_OK;
            } else {
                Log.e(DataSource.RE_TAG,"Bad script: "+fileName);
                return Status.RE_STATUS_BAD_SCRIPT_COMMAND;
            }
        }
    }

    private static String titleRegex = "^\\s*TITLE\\s*\".+?\"\\s*";
    private static String versionRegex = "\\s*VERSION\\s*\".+?\"\\s*";
    private static String stateMachineRegex;
    private static String stateRegex;
    private static String onRegex;
    private static String ahRegex;
    private static String stateMachineNameRegex = "^\\s*MACHINE\\s*\".+?\"";
    private static String stateNameRegex = "^\\s*STATE\\s*\".+?\"";
    private static String eventNameRegex ="^\\s*ON\\s*\".+?\"";



    private void handleStateMachines(String script) {
        Pattern stateMachinePattern = Pattern.compile(stateMachineRegex);
        Matcher stateMachineMatcher = stateMachinePattern.matcher(script);
        while(stateMachineMatcher.find()){
            handleStateMachine(stateMachineMatcher.group());
        }
    }

    private void handleStateMachine(String script) {
        String stateMachineName = getStateMachineName(script);
        script = removeStateMachineName(script);
        ReConfig reConfig= new ReConfig(context);
        StateMachineHandle stateMachineHandle = new StateMachineHandle();
        reConfig.reCreateStateMachine(stateMachineName,stateMachineHandle,context);
        handleStates(script,stateMachineHandle);
    }
    private void handleStates(String script, StateMachineHandle stateMachineHandle) {
        Pattern statePattern = Pattern.compile(stateRegex);
        Matcher stateMatcher = statePattern.matcher(script);
        boolean firstState = true;
        while(stateMatcher.find()){
            handleState(stateMatcher.group(),stateMachineHandle, firstState);
            firstState=false;
        }
    }

    private void handleState(String script, StateMachineHandle stateMachineHandle,boolean firstState) {
        String stateName = getStateName(script);
        script = removeStateName(script);
        ReConfig reConfig = new ReConfig(context);
        StateHandle stateHandle = new StateHandle();
        reConfig.reAddState(stateName,stateMachineHandle,stateHandle,context);
        if (firstState){
            reConfig.reSetInitialState(stateHandle,stateMachineHandle,context);
        }
        handleActions(script, stateHandle, stateMachineHandle);
    }

    private void handleActions(String script, StateHandle stateHandle, StateMachineHandle stateMachineHandle) {
        Pattern actionPattern = Pattern.compile(onRegex);
        Matcher actionMatcher = actionPattern.matcher(script);
        while (actionMatcher.find()){
            handleAction(actionMatcher.group(),stateHandle,stateMachineHandle);
        }
    }

    private void handleAction(String script, StateHandle stateHandle, StateMachineHandle stateMachineHandle) {
        String eventName = getEventName(script);
        script = removeEventName(script);
        ReConfig reConfig = new ReConfig(context);
        reConfig.reAddRule(eventName,script,stateHandle,stateMachineHandle,context);
    }

    private String removeEventName(String script) {
        return script.replaceAll(eventNameRegex,"");
    }

    private String getEventName(String script) {
        Pattern eventNamePattern = Pattern.compile(eventNameRegex);
        Matcher eventNameMatcher = eventNamePattern.matcher(script);
        String eventNameStatement = "";
        while (eventNameMatcher.find()){
            eventNameStatement=eventNameMatcher.group();
        }
        eventNameStatement=eventNameStatement.trim();
        eventNameStatement=eventNameStatement.replaceAll("^ON\\s*\"", "");
        eventNameStatement=eventNameStatement.replaceAll("\"$","");
        return eventNameStatement;
    }

    private String removeStateName(String script) {
        return script.replaceAll(stateNameRegex,"");
    }

    private String getStateName(String script) {
        Pattern stateNamePattern = Pattern.compile(stateNameRegex);
        Matcher stateNameMatcher = stateNamePattern.matcher(script);
        String stateNameStatement = "";
        while (stateNameMatcher.find()){
            stateNameStatement=stateNameMatcher.group();
        }
        stateNameStatement=stateNameStatement.trim();
        stateNameStatement=stateNameStatement.replaceAll("^STATE\\s*\"","");
        stateNameStatement=stateNameStatement.replaceAll("\"$","");
        return stateNameStatement;
    }

    private String removeStateMachineName(String script) {
        return script.replaceAll(stateMachineNameRegex,"");
    }

    private String getStateMachineName(String script) {
        Pattern stateMachineNamePattern = Pattern.compile(stateMachineNameRegex);
        Matcher stateMachineNameMatcher = stateMachineNamePattern.matcher(script);
        String stateMachineNameStatement="";
        while (stateMachineNameMatcher.find()) {
            stateMachineNameStatement=stateMachineNameMatcher.group();
        }
        stateMachineNameStatement=stateMachineNameStatement.trim();
        stateMachineNameStatement=stateMachineNameStatement.replaceAll("^MACHINE\\s*\"","");
        stateMachineNameStatement=stateMachineNameStatement.replaceAll("\"$","");
        return stateMachineNameStatement;
    }

    private void getVersion(String script) {
        Pattern versionPattern = Pattern.compile("^"+versionRegex);
        Matcher versionMatcher = versionPattern.matcher(script);
        String versionStatement = "";
        while (versionMatcher.find()){
            versionStatement = versionMatcher.group();
        }
        versionStatement=versionStatement.trim();
        versionStatement=versionStatement.replaceAll("^VERSION\\s*\"","");
        versionStatement=versionStatement.replaceAll("\"$","");
        scriptVersion=versionStatement;
    }


    private void getTitle(String script) {
        Pattern titlePattern = Pattern.compile(titleRegex);
        Matcher titleMatcher = titlePattern.matcher(script);
        String titleStatement = "";
        while (titleMatcher.find()){
            titleStatement = titleMatcher.group();
        }
        titleStatement=titleStatement.trim();
        titleStatement=titleStatement.replaceAll("^TITLE\\s*\"","");
        titleStatement=titleStatement.replaceAll("\"$","");
        scriptTitle=titleStatement;
    }

    private String removeTitle(String input) {
        return input.replaceAll(titleRegex,"");
    }


    private String removeVersion(String input) {
        return input.replaceAll("^"+versionRegex,"");
    }

    private String getActionHandlersRegex(ArrayList<String> actionHandlers) {
        String result = "";
        ArrayList<String> bracketContents = getBracketContents(actionHandlers);
        for (int i =0;i<bracketContents.size()-2;i++){
            result=result+"("+bracketContents.get(i)+")|";
        }
        result=result+"("+bracketContents.get(bracketContents.size()-1)+")";
        return result;
    }

    private ArrayList<String> getBracketContents(ArrayList<String> actionHandlers) {
        ArrayList<String> bracketContents = new ArrayList<>();
        for (int i =0;i<actionHandlers.size();i++){
            if (actionHandlers.get(i).equals(DataSource.TIMEOUT)){
                bracketContents.add(actionHandlers.get(i).trim() + "\\s*\\d+");
            } else {
                if (actionHandlers.get(i).equals(DataSource.EVENT)){
                    bracketContents.add(actionHandlers.get(i).trim()+"\\s*(\".+?\"){1,2}");
                } else {
                    bracketContents.add(actionHandlers.get(i).trim() + "\\s*\".+?\"");
                }
            }
        }
        return bracketContents;
    }

    private Status getFile() {
        StringBuilder text = new StringBuilder();
        try {
            File directory = context.getFilesDir();
            File scriptFile = new File(directory,fileName);

            BufferedReader br = new BufferedReader(new FileReader(scriptFile));
            String line;
            while ((line = br.readLine()) != null) {
                text.append(line);
                text.append('\n');
            }
            br.close() ;
            script = text.toString();
            return Status.RE_STATUS_OK;
        }catch (IOException e) {
            Log.e(FILEREADER_TAG, e.toString());
            return Status.RE_STATUS_FILE_READ_ERROR;
        }
    }
}
