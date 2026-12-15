package com.example.pregatiretest2textview;

import android.os.AsyncTask;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ExtractJSON extends AsyncTask<URL,Void,String> {

    List<Client> listaObiecte=new ArrayList<>();
    @Override
    protected String doInBackground(URL... urls) {
        HttpURLConnection connection = null;

        try{
            connection = (HttpURLConnection) urls[0].openConnection(); // connection primeste conexiune deschisa
            connection.setRequestMethod("GET"); //setez HTTP requestul sa fie GET
            InputStream ist = connection.getInputStream();//atribui variabilei ist inputStreamul conexiunii(ca sa am acces la el)

            InputStreamReader isr = new InputStreamReader(ist); //atribui inputStreamului un Reader, dar imi da taote datele deodata deci:
            BufferedReader br = new BufferedReader(isr);//fac un bufferedReader ca sa citest pe bucati

            String linie=null;
            String rezultat="";

            while((linie=br.readLine())!=null) //cat timp linie primeste o linie din BUfferedReader si nu e goala linia primita
            {
                rezultat+=linie;
            }

            //parasare JSON
            parsareJSON(rezultat);//trimit rezultat ca sa parsez ca json
            return rezultat;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //parsare JSON
    public void parsareJSON(String jsonStr){
        try{
            JSONObject jsonObject = new JSONObject(jsonStr); // declar un obiect JSON pe baza stringului obtinut din connection (jsonSTR=rezultat in cazul asta)
            //e un obiect ce are in el tot si acum este JSON nu mai e string
            JSONArray jsonArray=jsonObject.getJSONArray("clienti"); // din obiectul JSON c contine tot,
            // iau array ul care se numeste ca in streamul din connection("clienti":) in acest caz

            for (int i = 0; i < jsonArray.length(); i++)
            {
                JSONObject obj=jsonArray.getJSONObject(i);  //iau obiectele din jsonArray pe rand

                //salvez datele din obiectele JSON in variabile ca sa construiesc obiect cu ele, obj.getString("Eticheta JSON");
                String nume=obj.getString("Nume");
                String dataContract=obj.getString("DataContract");
                String tipAbonament=obj.getString("TipAbonament");
                float pret = Float.parseFloat(obj.getString("Pret"));

                boolean extraOptiuni=false;
                if(obj.getString("Extraoptiuni").equals("DA")) extraOptiuni=true;
                if(obj.getString("Extraoptiuni").equals("NU")) extraOptiuni=false;

                Client clientNou = new Client(nume,dataContract,tipAbonament,pret,extraOptiuni);
                listaObiecte.add(clientNou);
            }


        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
