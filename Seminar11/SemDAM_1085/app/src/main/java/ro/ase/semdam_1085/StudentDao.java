package ro.ase.semdam_1085;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

//interfata
@Dao
public interface StudentDAO {

    //INSERT
    @Insert
    void insert(Student student);

    @Insert
    void insert(List<Student> studentList);

    //GET
    @Query("select * from studenti")
    List<Student> getAll();

    @Query("select * from studenti where nume=:name")
    List<Student> getAllByName(String name);

    //DELETE
    @Delete
    void delete(Student student);

    //mai multi
    @Query("delete from studenti")
    void deleteAll();

    //UPDATE
    @Update
    void update(Student student);
}
