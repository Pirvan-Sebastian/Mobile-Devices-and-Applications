package ro.ase.semdam_1085;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

//aceasta implementare arata la Fel mereu
//@Database(entities = {clasele pe baza cui se face tabela},version = 1 (daca fac modificari la atributele clasei pun aici 2, si tot asa,exportSchema = false)
@Database(entities = {Student.class},version = 1, exportSchema = false)
@TypeConverters({DateConverter.class}) //adnotez ce clase pentru conversii foloseste!
public  abstract class StudentiDB extends RoomDatabase
{
    public static final String DB_NAME = "studenti.db";
    private static StudentiDB instanta;

    public static StudentiDB getInstanta(Context context)
    {
        if(instanta == null)
        {
            instanta = Room.databaseBuilder(context, StudentiDB.class,DB_NAME)
                    .allowMainThreadQueries().fallbackToDestructiveMigration().build();
            //allow asta ca sa nu punem o clasa Network pt fiecare operatie SQL
        }

        return instanta;
    }

    public abstract StudentDAO getStudentDao(); //ca sa pot apela operatiile din interfata!

}
