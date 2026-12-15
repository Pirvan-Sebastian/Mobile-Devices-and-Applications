package com.example.pregatiretest2textview;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Client.class}, version = 1)
public abstract class ClientiDB extends RoomDatabase {
    public static final String DB_NAME="clienti.db";
    private static ClientiDB instanta;
    public static ClientiDB getInstanta(Context context)
    {
        if(instanta==null)
        {                                                                    //thread.destruct.build
            instanta= Room.databaseBuilder(context, ClientiDB.class,DB_NAME).allowMainThreadQueries().fallbackToDestructiveMigration().build();
        }

        return instanta;
    }

    public abstract ClientDAO getClientDao(); //legatura cu DAO
}
