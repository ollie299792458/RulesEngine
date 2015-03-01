package com.ollieapps.rulesengine.rulesengine.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

/**
 * @author Oliver Black
 *
 * SQLite Helper class, contains constant strings that define the column and table names in the
 * Rules Engine database.
 * <p>
 * Defines the database structure for the Rules Engine, is normalised.
 */
public class reSQLh extends SQLiteOpenHelper{

    //list of tables with the table name over the column names, to avoid variable name duplication
    //some columns have to be commented out.

    /**
     * State machine table name
     */
    public static final String TABLE_STATE_MACHINES= "statemachines";
    public static final String COLUMN_STATE_MACHINE_NAME = "statemachinename";
    public static final String COLUMN_CURRENT_STATE = "currentstate";
    public static final String COLUMN_INITIAL_STATE = "initialstate";

    /**
     * State table name
     */
    public static final String TABLE_STATES = "states";
    public static final String COLUMN_STATE_ID="state_id";
    public static final String COLUMN_STATE_NAME ="statename";
    //public static final String COLUMN_STATE_MACHINE_NAME="statemachine_id";

    /**
     * Rule table name
     */
    public static final String TABLE_RULES = "rules";
    public static final String COLUMN_RULE_ID="rule_id";
    public static final String COLUMN_EVENT_NAME="eventname";
    //public static final String COLUMN_STATE_ID="state_id";

    /**
     * Action table name
     */
    public static final String TABLE_ACTIONS = "actions";
    public static final String COLUMN_ACTION_ID="action_id";
    public static final String COLUMN_ACTIONHANDLER_NAME="actionhandler";
    public static final String COLUMN_VALUE="value";
    public static final String COLUMN_SOURCE_NAME="sourcename";
    //public static final String COLUMN_RULE_ID="rule_id";

    /**
     * Action handler table name
     */
    public static final String TABLE_ACTIONHANDLERS = "actionhandlers";
    //public static final String COLUMN_ACTIONHANDLER_NAME="actionhandler";

    /**
     * Database name
     */
    public static final String DATABASE_NAME = "rulesengine.db";
    /**
     * Database version
     */
    public static final int DATABASE_VERSION = 1;

    /**
     * State machine table creation statement
     */
    public static final String TABLE_STATE_MACHINES_CREATE = "CREATE TABLE "
            + TABLE_STATE_MACHINES + "("
            + COLUMN_STATE_MACHINE_NAME + " TEXT PRIMARY KEY, "
            + COLUMN_CURRENT_STATE + " INTEGER, "
            + COLUMN_INITIAL_STATE + " INTEGER, "
            + "FOREIGN KEY("+COLUMN_CURRENT_STATE+") "
            + "REFERENCES "+TABLE_STATES+"("+COLUMN_STATE_ID+"), "
            + "FOREIGN KEY("+ COLUMN_INITIAL_STATE +") "
            + "REFERENCES "+TABLE_STATES+"("+COLUMN_STATE_ID+")"
            + ");";
    /**
     * State table creation statement
     */
    public static final String TABLE_STATES_CREATE = "CREATE TABLE "
            + TABLE_STATES + "("
            + COLUMN_STATE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_STATE_NAME + " TEXT NOT NULL, "
            + COLUMN_STATE_MACHINE_NAME + " TEXT NOT NULL, "
            + "FOREIGN KEY("+COLUMN_STATE_MACHINE_NAME+") "
            + "REFERENCES "+TABLE_STATE_MACHINES+"("+COLUMN_STATE_MACHINE_NAME+")"
            + ");";
    /**
     * Rule table creation statement
     */
    public static final String TABLE_RULES_CREATE = "CREATE TABLE "
            + TABLE_RULES + "("
            + COLUMN_RULE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_EVENT_NAME + " TEXT NOT NULL, "
            + COLUMN_STATE_ID + " INTEGER NOT NULL, "
            + "FOREIGN KEY("+COLUMN_STATE_ID+") "
            + "REFERENCES "+TABLE_STATES+"("+COLUMN_STATE_ID+")"
            + ");";
    /**
     * Action table creation statement
     */
    public static final String TABLE_ACTIONS_CREATE = "CREATE TABLE "
            + TABLE_ACTIONS + "("
            + COLUMN_ACTION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_ACTIONHANDLER_NAME + " TEXT NOT NULL, "
            + COLUMN_VALUE + " TEXT NOT NULL, "
            + COLUMN_SOURCE_NAME + " TEXT, "
            + COLUMN_RULE_ID + " INTEGER NOT NULL, "
            + "FOREIGN KEY("+COLUMN_RULE_ID+") "
            + "REFERENCES "+TABLE_RULES+"("+COLUMN_RULE_ID+"), "
            + "FOREIGN KEY("+COLUMN_ACTIONHANDLER_NAME+") "
            + "REFERENCES "+TABLE_ACTIONHANDLERS+"("+COLUMN_ACTIONHANDLER_NAME+")"
            + ");";
    /**
     * Action handler table creation statement
     */
    public static final String TABLE_ACTIONHANDLERS_CREATE = "CREATE TABLE "
            + TABLE_ACTIONHANDLERS + "("
            + COLUMN_ACTIONHANDLER_NAME + " TEXT PRIMARY KEY"
            + ");";

    public reSQLh(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * On create method, adds all tables to database, not really used by Rules Engine
     * @param database database to add tables to
     */
    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL(TABLE_STATE_MACHINES_CREATE);
        database.execSQL(TABLE_STATES_CREATE);
        database.execSQL(TABLE_RULES_CREATE);
        database.execSQL(TABLE_ACTIONS_CREATE);
        database.execSQL(TABLE_ACTIONHANDLERS_CREATE);
    }

    /**
     * Upgrade method, for managing database changes, not used by Rules Engine
     * @param db database to upgrade
     * @param oldVersion old version
     * @param newVersion new version
     */
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(reSQLh.class.getName(),
                "Upgrading database from version " + oldVersion + " to "
                        + newVersion + ", which will destroy all old data");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STATE_MACHINES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STATES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RULES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ACTIONHANDLERS);
        onCreate(db);
    }

}
