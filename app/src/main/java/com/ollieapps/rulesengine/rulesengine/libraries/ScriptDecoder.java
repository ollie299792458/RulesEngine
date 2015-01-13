package com.ollieapps.rulesengine.rulesengine.libraries;

import android.content.Context;
import android.util.Log;

import com.ollieapps.rulesengine.rulesengine.database.DataSource;
import com.ollieapps.rulesengine.rulesengine.enumerations.Status;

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
    //todo add groups
    public Status decode() {
        Status result = getFile();
        if (Status.RE_STATUS_FILE_READ_ERROR==result){
            return result;
        } else {
            script = script.trim();
            String[] lines = script.split("\n");
            for (int i =0;i<lines.length;i++){
                lines[i]=lines[i].trim();
                if (lines[i].length()!=0){
                    if (lines[i].charAt(0)=='#'){
                        lines[i]="";
                    }
                }
            }

            script = Arrays.toString(lines);
            actionHandlers = RuleDecoder.getActionHandlers(context);
            String aHR = getActionHandlersRegex(actionHandlers);
            if (script.matches(
                    "^\\s*TITLE\\s+\".+\"" +
                    "\\s+VERSION\\s+\".+\"" +
                    "\\s+(MACHINE\\s+\".+\"" +
                        "\\s+(STATE\\s+\".+\"" +
                            "\\s+(ON\\s+\".+\"" +
                                    "(\\s+"+aHR + "\\s+)|(" +
                                        "BEGIN\\s+" +
                                            "(\\s+"+aHR + "\\s+:\\s+)*" +
                                        "END)" +
                                ")*\\s+" +
                            ")*\\s+" +
                        ")*\\s*$"
            )) {
                Pattern titlePattern = Pattern.compile("^\\s*TITLE\\s+\".+\"");
                Matcher titleMatcher = titlePattern.matcher(script);
                String titleStatement = "";
                while (titleMatcher.find()){
                    titleStatement = titleMatcher.group(1);
                }
                titleStatement=titleStatement.trim();
                
                return Status.RE_STATUS_OK;
            } else {
                Log.e(FILEREADER_TAG,"Bad script");
                return Status.RE_STATUS_BAD_SCRIPT_COMMAND;
            }
        }
    }

    private String getActionHandlersRegex(ArrayList<String> actionHandlers) {
        String result = "";
        for (int i =0;i<actionHandlers.size();i++){
            if (actionHandlers.get(i).equals(DataSource.TIMEOUT)){
                result=result+"|(" + actionHandlers.get(i).trim() + "\\s+\\d+)";
            } else {
                if (actionHandlers.get(i).equals(DataSource.EVENT)){
                    result=result+"|("+actionHandlers.get(i).trim()+"\\s+(\".+\"){1,2})";
                } else {
                    result = result + "|(" + actionHandlers.get(i).trim() + "\\s+\".+\")";
                }
            }
        }
        return result;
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
