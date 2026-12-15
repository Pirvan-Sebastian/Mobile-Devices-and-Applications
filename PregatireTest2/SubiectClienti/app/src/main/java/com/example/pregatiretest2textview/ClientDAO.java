package com.example.pregatiretest2textview;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ClientDAO {
    @Insert //cu astea ii zic ce opratiunie SQL sa faca
    void insert(Client client); // un singur client
    @Insert
    void insert(List<Client> clientList); // o lista de clienti

    //Iau toate intrarile din BD------------------------------
    @Query("SELECT * FROM CLIENTI") // @Query executa un query SQL cand apelez functia de sub si returneaza de tipul functiei de mai jos
    List<Client> getAll();

    //SORTARE----------------------
    @Query("SELECT * FROM CLIENTI ORDER BY pret DESC ") //ASC pt crescator
    List<Client> getAllSorted();

    //FILTRARE----------------------------------
    @Query("SELECT * FROM CLIENTI WHERE pret >= 100")
    List<Client> getFilteredByPret();
    //SAU filtrare cu valoare dinamica
    @Query("SELECT * FROM CLIENTI WHERE pret >= :prag") //ca la PL/SQL accesez data argumentul prag cu :argument
    List<Client> getFilteredByPretDinamic(float prag);

    @Query("SELECT * FROM CLIENTI WHERE extraOptiuni='DA'")
    List<Client> getAllExtra();

    //COUNT-----------
    @Query("SELECT COUNT(*) FROM clienti")
    int getTotalCount();

    @Query("SELECT COUNT(*) FROM CLIENTI WHERE PRET>=100")
    int getTotalCountByPret();

    //STERGERE
    @Delete
    void delete(Client client);

    @Query("DELETE FROM clienti")
    void deleteAll();

}
