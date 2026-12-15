package com.example.pregatiretest2textview;

import android.os.AsyncTask;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ExtractCSV extends AsyncTask<URL,Void,String> {
    List<Client> listaObiecte = new ArrayList<>();

    @Override
    protected String doInBackground(URL... urls) {
        HttpURLConnection connection = null;
        try{
           connection = (HttpURLConnection) urls[0].openConnection();
           connection.setRequestMethod("GET");
            InputStream ist= connection.getInputStream();

            InputStreamReader isr = new InputStreamReader(ist);
            BufferedReader br = new BufferedReader(isr);

            String linie=null;
            String rezultat="";
            //pana aici este exact la fel ca la JSON dar in loc sa apelez parsareJSON dupa while
            //in care consturiesc rezultat tratez direct fiecare linie in while
            while((linie=br.readLine())!=null)
            {
                // creez un vector(valori) cu toate elementele din linie sparte dupa separator(,)
                String[] valori = linie.split(",");

                //aici EXACT LA FEL CA LA JSON fac variabilele si le atribui valoarea de la poz la care sunt in linie CSV
                // (.trim() ca sa scapam ed spatii goale)
                String nume=valori[0].trim();
                String dataContract=valori[1].trim();
                String tipAbonament=valori[2].trim();
                float pret=Float.parseFloat(valori[3].trim());

                boolean extraOptiuni=false;
                if(valori[4].trim().equals("DA")) extraOptiuni=true;
                if(valori[4].trim().equals("NU")) extraOptiuni=false;

                Client clientNou= new Client(nume,dataContract,tipAbonament,pret,extraOptiuni);
                listaObiecte.add(clientNou);

//                rezultat+=linie+"\n";
            }

            return rezultat;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
