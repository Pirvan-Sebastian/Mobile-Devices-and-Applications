# Ghid Complet Pas cu Pas — Rezolvarea Subiectului de Test (Android Studio / DAM)

Acest tutorial este construit ca un **plan de execuție cap-coadă**, ca pentru cineva care vrea să știe exact **în ce fișier intră**, **ce trage cu drag & drop**, **ce cod scrie** și **de ce**.

> [!TIP]
> **Strategia de test (ordinea optimă de rezolvare):**
> 1. **Faza 0:** Creezi proiectul + adaugi permisiunea de Internet și librăria Room (ca să se descarce Gradle din prima).
> 2. **Faza 1:** Creezi **Modelul & Baza de date Room** (`Student` / `Client`, `DAO`, `Database`).
> 3. **Faza 2:** Construiești **Interfața (UI)** — cu Drag & Drop + XML (`Meniu` sau `4 Butoane` + `TextView` + a doua activitate `Despre`).
> 4. **Faza 3:** Scrii clasa de **Rețea & Parsare** (**JSON** sau **CSV**).
> 5. **Faza 4:** Legi totul în **`MainActivity`** și **`DespreActivity`** (Încarcă fișier -> Salvează date -> Încarcă date -> Despre/Statistică).
> 6. **Faza 5:** Rulezi aplicația și verifici baza de date în **App Inspection**.

---

## FAZA 0: Crearea proiectului, Permisiuni și Dependențe Room

### Pasul 0.1 — Creează proiectul în Android Studio
1. Deschide **Android Studio** -> **New Project** -> alege **Empty Views Activity** *(ATENȚIE: să fie **Empty Views Activity**, NU „Empty Activity” cu logo Compose, pentru că voi lucrați cu XML și Java!)*.
2. Apasă **Next**:
   - **Name**: ex. `TestDAM` (sau numele cerut)
   - **Language**: **Java** *(foarte important, nu Kotlin!)*
   - **Build configuration language**: **Kotlin DSL (`build.gradle.kts`)** *(exact ca în proiectul vostru de seminar)*
   - **Minimum SDK**: **API 24** (`Android 7.0`)
3. Apasă **Finish** și așteaptă să se termine prima sincronizare Gradle (jos în dreapta).

---

### Pasul 0.2 — Adaugă dependențele pentru Room (`build.gradle.kts`)
1. În panoul din stânga (**Project**), asigură-te că sus e selectat **Android**.
2. Deschide **Gradle Scripts** -> **`build.gradle.kts (Module :app)`** *(al doilea `build.gradle.kts`, cel cu `:app` în paranteză!)*.
3. Mergi jos de tot în blocul `dependencies { ... }` și adaugă cele două linii pentru Room:

```kotlin
dependencies {
    // ... celelalte linii existente le lași neatins ...

    // Biblioteca ROOM (exact versiunea din seminar)
    implementation("androidx.room:room-runtime:2.4.0-alpha03")
    annotationProcessor("androidx.room:room-compiler:2.4.0-alpha03")
}
```

4. Sus în dreapta va apărea o bară albastră cu **Sync Now** -> apasă pe **Sync Now** și așteaptă să apară jos `BUILD SUCCESSFUL`.

> [!NOTE]
> Dacă proiectul de la test folosește **Groovy (`build.gradle`)** în loc de `.kts`, sintaxa este fără paranteze și cu apostrof:
> ```groovy
> implementation 'androidx.room:room-runtime:2.4.0-alpha03'
> annotationProcessor 'androidx.room:room-compiler:2.4.0-alpha03'
> ```

---

### Pasul 0.3 — Adaugă permisiunea de Internet (`AndroidManifest.xml`)
Fără această permisiune, aplicația **crapă instant** când încearcă să citească fișierul JSON/CSV de pe internet.

1. În panoul din stânga: **app** -> **manifests** -> deschide **`AndroidManifest.xml`**.
2. **Deasupra** tag-ului `<application ...>` adaugă permisiunea de Internet (și opțional `ACCESS_NETWORK_STATE`).
3. **În interiorul** tag-ului `<application ...>` adaugă `android:usesCleartextTraffic="true"` (pentru cazurile în care linkul din subiect începe cu `http://` în loc de `https://`, altfel Android 9+ blochează conexiunea!).

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <!-- 1. Permisiunea pentru acces la internet -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <application
        android:usesCleartextTraffic="true"
        android:allowBackup="true"
        ... >

        <!-- Aici sunt activitățile (le configurăm la Faza 2) -->

    </application>
</manifest>
```

---

### Pasul 0.4 — Verifică tema aplicației ca să ai bară de titlu și meniu (`themes.xml`)
> [!IMPORTANT]
> **Capcană clasică în versiunile noi de Android Studio!**
> Proiectele noi vin uneori cu tema `Theme.Material3.DayNight.NoActionBar`. Dacă tema are **`NoActionBar`**, NU vei vedea nici titlul activității (*„Proba practică II...”*) și nici meniul din colțul dreapta-sus!

1. Mergi în **app** -> **res** -> **values** -> **themes** -> deschide **`themes.xml`** (și `themes.xml (night)` dacă există).
2. Verifică linia `<style name="Base.Theme...." parent="...">`.
3. Dacă la final scrie `.NoActionBar`, șterge `.NoActionBar` sau schimbă părintele în **`Theme.MaterialComponents.DayNight.DarkActionBar`** (sau `Theme.AppCompat.Light.DarkActionBar`):

```xml
<resources xmlns:tools="http://schemas.android.com/tools">
    <style name="Base.Theme.TestDAM" parent="Theme.MaterialComponents.DayNight.DarkActionBar">
        <!-- Restul proprietăților rămân la fel -->
    </style>

    <style name="Theme.TestDAM" parent="Base.Theme.TestDAM" />
</resources>
```

---

## FAZA 1: Clasa Model & Baza de Date Room

În test, prima cerință este mereu: *„Să se definească o clasă pe baza structurii fișierului de intrare. În cadrul clasei se vor genera constructori, metoda `toString()` și funcții de acces la datele membre.”* + salvarea în **Room**.

Unde creăm clasele Java?
În panoul din stânga: **app** -> **java** -> **`ro.ase.<numele_proiectului>`** (pachetul care conține `MainActivity`) -> **Click dreapta pe pachet -> New -> Java Class**.

Vom crea pe rând **3 fișiere** (nu ai nevoie de `DateConverter`, deoarece la test se folosesc doar tipuri simple: `String`, `int`, `float`/`double`, `boolean`):

### Pasul 1.1 — Clasa Entitate (ex. `Student.java` sau `Client.java`)
> [!TIP]
> **Cum știi ce câmpuri să pui în clasă?**
> Deschizi linkul din subiect în browser (ex. `https://cristianciurea.ase.ro/upload/customers.txt` sau JSON-ul) și te uiți la coloane/chei.
> Exemplu adaptat cu toate tipurile uzuale (`Student`): `nume` (`String`), `varsta` (`int`), `medie` (`float`), `facultate` (`String`), `areBursa` (`boolean`).
> Dacă la test primești `Client` (ex. `nume`, `varsta`, `oras`, `sold`), aplici **exact aceleași reguli**, doar schimbi numele clasei și câmpurile!

**Pași în Android Studio:**
1. Click dreapta pe pachet -> **New -> Java Class** -> scrie `Student` -> Enter.
2. Scrie câmpurile clasei + `private int id;` (obligatoriu pentru Room!).
3. **Generare automată** (nu le scrie de mână la test, durează 3 secunde!):
   - Apasă **`Alt + Insert`** (sau Click dreapta în cod -> **Generate...**):
     - Alege **Constructor** -> selectează toate câmpurile **FĂRĂ `id`** -> OK.
     - Mai generează un constructor gol (`public Student() {}`) dacă ai nevoie de el, dar pune-i **`@Ignore`** deasupra! *(Room acceptă un singur constructor; pe al doilea îl ignori cu `@Ignore`!)*.
     - Apasă din nou **`Alt + Insert`** -> **Getter and Setter** -> selectează **TOATE** câmpurile (inclusiv `id`!) -> OK.
     - Apasă din nou **`Alt + Insert`** -> **toString()** -> selectează câmpurile relevante -> OK.
4. Pune adnotările Room: `@Entity(tableName = "studenti")` deasupra clasei și `@PrimaryKey(autoGenerate = true)` deasupra lui `id`.

**Cod complet (`Student.java`):**
```java
package ro.ase.semdam_1085; // <-- Păstrează numele pachetului TĂU de pe prima linie!

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "studenti") // Numele tabelei în baza de date
public class Student implements Serializable {

    @PrimaryKey(autoGenerate = true) // Cheie primară generată automat (1, 2, 3...)
    private int id;

    private String nume;
    private int varsta;
    private float medie;
    private String facultate;
    private boolean areBursa;

    // Room are voie să vadă UN SINGUR constructor.
    // Dacă avem nevoie și de constructor fără parametri, punem @Ignore!
    @Ignore
    public Student() {
    }

    // Constructorul principal folosit de Room și de noi la parsare (FĂRĂ id!)
    public Student(String nume, int varsta, float medie, String facultate, boolean areBursa) {
        this.nume = nume;
        this.varsta = varsta;
        this.medie = medie;
        this.facultate = facultate;
        this.areBursa = areBursa;
    }

    // Getteri și Setteri (generați cu Alt+Insert)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public int getVarsta() { return varsta; }
    public void setVarsta(int varsta) { this.varsta = varsta; }

    public float getMedie() { return medie; }
    public void setMedie(float medie) { this.medie = medie; }

    public String getFacultate() { return facultate; }
    public void setFacultate(String facultate) { this.facultate = facultate; }

    public boolean isAreBursa() { return areBursa; }
    public void setAreBursa(boolean areBursa) { this.areBursa = areBursa; }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", nume='" + nume + '\'' +
                ", varsta=" + varsta +
                ", medie=" + medie +
                ", facultate='" + facultate + '\'' +
                ", areBursa=" + areBursa +
                '}';
    }
}
```

---

### Pasul 1.2 — Interfața DAO (`StudentDAO.java`)
Aici scrii toate operațiile SQL pe tabelă: inserare, selectare totală, **sortare (Model 1)**, **filtrare (Model 2)**, **numărare pentru statistică (Model 1)**.

1. Click dreapta pe pachet -> **New -> Java Class** -> selectează **Interface** (din lista de sub nume!) -> scrie `StudentDAO` -> Enter.

```java
package ro.ase.semdam_1085; // <-- Pachetul tău

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface StudentDAO {

    // 1. INSERARE (un obiect sau toată lista odată)
    @Insert
    void insert(Student student);

    @Insert
    void insert(List<Student> studentList);

    // 2. SELECTARE TOATE
    @Query("SELECT * FROM studenti")
    List<Student> getAll();

    // 3A. SORTARE (pentru Modelul 1: "toate înregistrările sortate după un câmp")
    // DESC = descrescător, ASC = crescător
    @Query("SELECT * FROM studenti ORDER BY medie DESC")
    List<Student> getAllSortedByMedieDesc();

    @Query("SELECT * FROM studenti ORDER BY nume ASC")
    List<Student> getAllSortedByNumeAsc();

    // 3B. FILTRARE (pentru Modelul 2 / InfoTest2: "doar înregistrările care îndeplinesc un criteriu")
    // :prag sau :fac sunt parametri (exact ca în PL/SQL)
    @Query("SELECT * FROM studenti WHERE medie >= :prag")
    List<Student> getByMedieMinima(float prag);

    // ATENȚIE la majuscule/minuscule în SQLite! LOWER(...) evită problema "csie" vs "CSIE"
    @Query("SELECT * FROM studenti WHERE LOWER(facultate) = LOWER(:fac)")
    List<Student> getByFacultate(String fac);

    @Query("SELECT * FROM studenti WHERE LOWER(facultate) = 'csie'")
    List<Student> getStudentiCSIE();

    @Query("SELECT * FROM studenti WHERE areBursa = 1")
    List<Student> getBursieri();

    // 4. NUMĂRARE ÎN SQL (OBLIGATORIU cu COUNT(*), NU cu .size() pe listă!)
    @Query("SELECT COUNT(*) FROM studenti")
    int getCountTotal();

    @Query("SELECT COUNT(*) FROM studenti WHERE medie >= :prag")
    int countByMedieMinima(float prag);

    // 5. ȘTERGERE / ACTUALIZARE (opțional, util dacă vrei să golești tabela)
    @Delete
    void delete(Student student);

    @Query("DELETE FROM studenti")
    void deleteAll();

    @Update
    void update(Student student);
}
```

---

### Pasul 1.3 — Clasa Bazei de Date (`StudentiDB.java`)
Această clasă arată **mereu la fel** indiferent de proiect (schimbi doar numele clasei Entitate, numele fișierului `.db` și numele metodei DAO).

1. Click dreapta pe pachet -> **New -> Java Class** -> scrie `StudentiDB` -> Enter.

```java
package ro.ase.semdam_1085; // <-- Pachetul tău

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// entities = {ClasaTa.class}
// version = 1 (dacă modifici câmpurile entității mai târziu, mărești version la 2)
@Database(entities = {Student.class}, version = 1, exportSchema = false)
public abstract class StudentiDB extends RoomDatabase {

    public static final String DB_NAME = "studenti.db";
    private static StudentiDB instanta;

    public static StudentiDB getInstanta(Context context) {
        if (instanta == null) {
            instanta = Room.databaseBuilder(context, StudentiDB.class, DB_NAME)
                    .allowMainThreadQueries()           // Ne lasă să rulăm interogările fără thread separat
                    .fallbackToDestructiveMigration()   // Recreează DB dacă schimbăm versiunea
                    .build();
        }
        return instanta;
    }

    public abstract StudentDAO getStudentDao();
}
```



---

## FAZA 2: Crearea Activităților și a Interfeței (Drag & Drop + XML)

### Pasul 2.1 — Creează a doua activitate (`DespreActivity`)
1. În panoul din stânga, click dreapta pe pachet (`ro.ase....`) -> **New -> Activity -> Empty Views Activity**.
2. La **Activity Name** scrie: `DespreActivity` (layout-ul se va genera automat `activity_despre.xml`).
3. Apasă **Finish**.

### Pasul 2.2 — Setează titlurile celor două activități
Cerința din ambele subiecte: *„Creați două activități cu titlurile: `Proba practică II ([Nume și prenume student])` și `Despre`.”*


**În `app/manifests/AndroidManifest.xml`:**
```xml
        <activity
            android:name=".DespreActivity"
            android:label="Despre"
            android:exported="false" />

        <activity
            android:name=".MainActivity"
            android:label="Proba practică II (Popescu Ion)" //PUN ASTA
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
```

---

### Pasul 2.3 — Interfața pentru `MainActivity` + Legarea imediată (MENIU vs. 4 BUTOANE)


**Alege O SINGURĂ variantă în funcție de Cerința 3 din subiectul tău:**

| Criteriu | VARIANTA A: Meniu principal (Model 1) | VARIANTA B: 4 Butoane pe ecran (Model 2) |
| :--- | :--- | :--- |
| **Unde sunt acțiunile?** | În bara de sus (`⋮` / Options Menu) definite în `res/menu/meniu_principal.xml` | 4 obiecte `Button` așezate sus în `activity_main.xml` |
| **Cum arată `activity_main.xml`?** | Doar `ScrollView` + `TextView` (sau `ListView`) pe **tot ecranul** | Sus 4 `Button` (2 rânduri x 2 coloane), jos `ScrollView` + `TextView` (sau `ListView`) |
| **Unde scrii codul la click?** | În `onOptionsItemSelected(...)` (4 `if`-uri) din `MainActivity.java` | În 4 `setOnClickListener(...)` din `onCreate()` în `MainActivity.java` |

---

#### VARIANTA A: MENIU PRINCIPAL (pas cu pas + legat imediat în `MainActivity`)

##### Pas A1 — Creezi folderul `menu` și fișierul `meniu_principal.xml` cu cele 4 opțiuni
1. În panoul din stânga (**Android**), click dreapta pe folderul **`res`** -> **New -> Android Resource Directory**.
2. La **Resource type** alege **`menu`** -> **OK**. (Acum ai folderul `res/menu`).
3. Click dreapta pe folderul **`menu`** -> **New -> Menu Resource File** -> la File name scrie **`meniu_principal`** -> **OK**.
4. Acum adaugi cele 4 opțiuni în `meniu_principal.xml`:
   - **Cu Drag & Drop (tab Design):**
     - Din **Palette**, trage **`Menu Item`** de **4 ori** în **Component Tree**.
     - Dă click pe fiecare `item` pe rând și în panoul din dreapta (**Attributes**) completează:
       1. `id`: `opt_incarca_fisier` | `title`: `Încarcă fișier`
       2. `id`: `opt_salveaza_date` | `title`: `Salvează date`
       3. `id`: `opt_incarca_date` | `title`: `Încarcă date`
       4. `id`: `opt_despre` | `title`: `Despre` *(sau `Statistică` dacă așa cere subiectul!)*
   - **Sau direct în tab-ul Code (`res/menu/meniu_principal.xml`):**

```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:id="@+id/opt_incarca_fisier"
        android:title="Încarcă fișier" />
    <item
        android:id="@+id/opt_salveaza_date"
        android:title="Salvează date" />
    <item
        android:id="@+id/opt_incarca_date"
        android:title="Încarcă date" />
    <item
        android:id="@+id/opt_despre"
        android:title="Despre" />
</menu>
```

##### Pas A2 — Faci meniul SĂ APARĂ pe ecran (`MainActivity.java`)
1. Deschide **`MainActivity.java`**.
2. Mergi **după** acolada de închidere `}` a metodei `onCreate(...)`, dar **înainte** de ultima acoladă `}` a clasei `MainActivity`.
3. Adaugă metoda `onCreateOptionsMenu` exact ca mai jos *(truc: dacă începi să scrii `onCreateOptionsMenu` și apeși `Enter`, Android Studio o generează automat)*:

```java
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);
		
		
    } // <-- AICI se termină onCreate

    // === ADAUGĂ AICI (sub onCreate, în interiorul clasei) ===
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.meniu_principal, menu);
        return true;
    }

} // <-- Ultima acoladă a clasei MainActivity
```
*(Dacă `Menu` e roșu, apasă `Alt + Enter` pe el -> Import class `android.view.Menu`.)*
> **Verificare rapidă:** Dacă apeși acum **Run ▶**, trebuie să vezi sus în dreapta iconița de meniu (`⋮`) cu cele 4 opțiuni! (Dacă nu apare, verifică Pasul 0.4 să nu ai `NoActionBar` în `themes.xml`.)

##### !DACA NU APARE @Override singur apas ctrl+o si caut functia pe acolo!

##### Pas A3 — Pui scheletul gol pentru apăsarea pe cele 4 opțiuni (`MainActivity.java`)
Tot în `MainActivity.java`, chiar **sub** `onCreateOptionsMenu(...)` (înainte de ultima acoladă `}` a clasei), adaugă metoda `onOptionsItemSelected` cu cele 4 `if`-uri goale (le umplem pe rând la Faza 4!):

```java
    // ... metoda onCreateOptionsMenu de mai sus ...
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.meniu_principal, menu);
        return true;
    }

    // === ADAUGĂ AICI (imediat sub onCreateOptionsMenu) ===
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.opt_incarca_fisier) 
        {
            Toast.makeText(this, "Click Încarcă fișier", Toast.LENGTH_SHORT).show();
            // TODO Faza 4 (Pasul 4.2): aici apelăm citirea JSON / CSV
            return true;
        } else if (id == R.id.opt_salveaza_date) {
            Toast.makeText(this, "Click Salvează date", Toast.LENGTH_SHORT).show();
            // TODO Faza 4 (Pasul 4.3): aici salvăm în Room
            return true;
        } else if (id == R.id.opt_incarca_date) {
            Toast.makeText(this, "Click Încarcă date", Toast.LENGTH_SHORT).show();
            // TODO Faza 4 (Pasul 4.4): aici citim din Room și afișăm
            return true;
        } else if (id == R.id.opt_despre) {
            Toast.makeText(this, "Click Despre", Toast.LENGTH_SHORT).show();
            // TODO Faza 4 (Pasul 4.5): aici deschidem DespreActivity
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

} // <-- Ultima acoladă a clasei MainActivity
```

##### Pas A4 — Pui `TextView`-ul (sau `ListView`) pe tot ecranul în `activity_main.xml` și îl legi în `MainActivity.java`
1. Deschide `app/res/layout/activity_main.xml`.
2. **Dacă subiectul cere `TextView`:**
   - **Cu Drag & Drop (tab Design):**
     1. Șterge `TextView`-ul „Hello World” implicit.
     2. Din **Palette -> Containers**, trage un **`ScrollView`** pe ecran (ca să poți da scroll dacă sunt multe rezultate!).
     3. În **Attributes**, la `ScrollView`, apasă pe cele 4 `+` din **Constraint Widget** (Sus=0, Jos=0, Stânga=0, Dreapta=0) și setează `layout_width` = **`0dp`** și `layout_height` = **`0dp`** -> ocupă **100% din ecran**.
     4. În **Component Tree**, sub `ScrollView` există un `LinearLayout`; trage în el un **`TextView`** (din **Palette -> Text**), setează-i `id` = **`tvRezultate`**, `layout_width` = `match_parent`, `layout_height` = `wrap_content`, `text` = `""` (gol).
   - **Sau direct în tab-ul Code (`activity_main.xml`):**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context=".MainActivity">

    <ScrollView
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_margin="8dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical">

            <TextView
                android:id="@+id/tvRezultate"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text=""
                android:textSize="16sp" />
        </LinearLayout>
    </ScrollView>

</androidx.constraintlayout.widget.ConstraintLayout>
```

3. **Acum îl legi în `MainActivity.java`** (vezi exact cele două locuri marcate mai jos):

```java
public class MainActivity extends AppCompatActivity {

    // === 1. ADAUGĂ AICI (deasupra lui onCreate) ===
    TextView tvRezultate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        // ... codul existent pentru insets ...
        // === 2. ADAUGĂ AICI (în interiorul lui onCreate, sub setTitle) ===
        tvRezultate = findViewById(R.id.tvRezultate);
    }

    // ... metodele de meniu (onCreateOptionsMenu, onOptionsItemSelected) ...
}
```

---

#### VARIANTA B: 4 BUTOANE + `TextView` (pas cu pas + legat imediat în `MainActivity`)

##### Pas B1 — Construiești interfața în `activity_main.xml` (4 Butoane sus + `TextView` pe restul ecranului)
1. Deschide `app/res/layout/activity_main.xml`.
2. **Cu Drag & Drop (tab Design):**
   - Șterge `TextView`-ul „Hello World” dacă există.
     1. În `ScrollView`, trage un **`TextView`** cu `id` = **`tvRezultate`**.
   - **Sau direct în tab-ul Code (`activity_main.xml`):**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="8dp"
    tools:context=".MainActivity">

    <!-- Rândul 1 de butoane -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal">

        <Button
            android:id="@+id/btnIncarcaFisier"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_margin="4dp"
            android:layout_weight="1"
            android:text="Încarcă fișier" />

        <Button
            android:id="@+id/btnSalveazaDate"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_margin="4dp"
            android:layout_weight="1"
            android:text="Salvează date" />
    </LinearLayout>

    <!-- Rândul 2 de butoane -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal">

        <Button
            android:id="@+id/btnIncarcaDate"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_margin="4dp"
            android:layout_weight="1"
            android:text="Încarcă date" />

        <Button
            android:id="@+id/btnDespre"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_margin="4dp"
            android:layout_weight="1"
            android:text="Despre" />
    </LinearLayout>

    <!-- TextView în ScrollView care ocupă TOATĂ suprafața rămasă (layout_height="0dp" + layout_weight="1") -->
    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_marginTop="8dp"
        android:layout_weight="1">

        <TextView
            android:id="@+id/tvRezultate"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text=""
            android:textSize="16sp" />
    </ScrollView>

</LinearLayout>
```

##### Pas B2 — Legi cele 4 butoane și `TextView`-ul imediat în `MainActivity.java` (cu click-uri goale)
Deschide **`MainActivity.java`** și pune cele două blocuri exact în locurile marcate mai jos (unul **deasupra** lui `onCreate()`, celălalt **în interiorul** lui `onCreate()`, sub `setTitle(...)`):

```java
public class MainActivity extends AppCompatActivity {

    // === 1. ADAUGĂ AICI (în clasă, deasupra lui onCreate) ===
    TextView tvRezultate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // === 2. ADAUGĂ AICI (în interiorul lui onCreate, sub setTitle) ===
        tvRezultate = findViewById(R.id.tvRezultate);

		//DECLAR variabile pentru toate butoanele
        Button btnIncarcaFisier = findViewById(R.id.btnIncarcaFisier);
        Button btnSalveazaDate = findViewById(R.id.btnSalveazaDate);
        Button btnIncarcaDate = findViewById(R.id.btnIncarcaDate);
        Button btnDespre = findViewById(R.id.btnDespre);

		//declar functii poentru butoane
        btnIncarcaFisier.setOnClickListener(v -> {
            Toast.makeText(this,"Click Încarcă fișier",Toast.LENGTH_SHORT).show();
            // TODO Faza 4 (Pasul 4.2): aici apelăm citirea JSON / CSV
        });

        btnSalveazaDate.setOnClickListener(v -> {
            Toast.makeText(this, "Click Salvează date", Toast.LENGTH_SHORT).show();
            // TODO Faza 4 (Pasul 4.3): aici salvăm în Room
        });

        btnIncarcaDate.setOnClickListener(v -> {
            Toast.makeText(this, "Click Încarcă date", Toast.LENGTH_SHORT).show();
            // TODO Faza 4 (Pasul 4.4): aici citim din Room și afișăm
        });

        btnDespre.setOnClickListener(v -> {
            Toast.makeText(this, "Click Despre", Toast.LENGTH_SHORT).show();
            // TODO Faza 4 (Pasul 4.5): aici deschidem DespreActivity
        });
    } // <-- Aici se termină onCreate()

} // <-- Ultima acoladă a clasei MainActivity
```
> **Verificare rapidă:** Apasă **Run ▶** acum! Trebuie să vezi titlul sus, cele 4 butoane pe 2 rânduri și la apăsarea fiecărui buton să apară Toast-ul de test!

---
#### Ce faci dacă subiectul îți cere **`ListView`** în loc de **`TextView`**? (conform `InfoTest2.txt`)
Este chiar mai simplu cu Drag & Drop (nu ai nevoie de `ScrollView`, pentru că `ListView` are scroll automat!):
1. În **Design**, în loc de `ScrollView + TextView`, tragi din **Palette -> Legacy -> `ListView`**:
   - La **Varianta A (Meniu)**: `0dp x 0dp` legat de toate 4 marginile.
   - La **Varianta B (4 Butoane)**: sub cele 2 rânduri de butoane, cu `layout_width="match_parent"`, `layout_height="0dp"`, `layout_weight="1"`.
2. Îi pui `id` = **`listView`**.
3. În `MainActivity.java`, în loc de `TextView tvRezultate;`, declari `ListView listView;` și în `onCreate()` scrii `listView = findViewById(R.id.listView);`.
4. Exemplu XML (pentru Varianta A):

```xml
    <ListView
        android:id="@+id/listView"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:layout_margin="8dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />
```

---

### Pasul 2.4 — Layout-ul pentru a doua activitate (`activity_despre.xml`)
1. Deschide `app/res/layout/activity_despre.xml`.
2. **Cu Drag & Drop (tab Design):**
   - Din **Palette -> Text**, trage un **`TextView`** pe mijlocul ecranului.
   - Leagă-l cu constrângeri (Sus, Stânga, Dreapta — sau apasă butonul de baghetă magică *Infer Constraints*).
   - În **Attributes**, pune-i `id` = **`tvStatistica`** și `textSize` = `20sp`.
3. **Sau în tab-ul Code:**

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context=".DespreActivity">

    <TextView
        android:id="@+id/tvStatistica"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_margin="16dp"
        android:gravity="center"
        android:text="Statistică"
        android:textSize="20sp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

## FAZA 3: Citirea de pe Internet — JSON vs. CSV/TXT (Față în Față!)

Aceasta este partea cea mai importantă a testului. În Android **nu ai voie să faci cereri de rețea pe firul principal (UI Thread)**, altfel primești `NetworkOnMainThreadException`. De aceea extindem `AsyncTask<URL, Void, String>`

### Tabel Comparativ: JSON vs. CSV / TXT

| Aspect | Citire din **JSON** | Citire din **CSV / TXT** |
| :--- | :--- | :--- |
| **Cum arată fișierul sursă?** | `{ "studenti": [ { "Nume": "Ion", "Varsta": 21, "Medie": 9.5 }, ... ] }` *(sau direct `[ { ... } ]`)* | Linii de text separate prin virgulă `,` (sau `;`):<br>`Ion Popescu,21,9.5,CSIE,true` |
| **Cum citești conținutul de pe URL?** | **IDENTIC!** `HttpURLConnection` -> `InputStream` -> `BufferedReader` linie cu linie. | **IDENTIC!** `HttpURLConnection` -> `InputStream` -> `BufferedReader` linie cu linie. |
| **Diferența majoră** | Construiești un `String` mare cu tot fișierul, apoi folosești `JSONObject` și `JSONArray` (din `org.json`). | Fiecare linie citită de `br.readLine()` este o înregistrare! O spargi în bucăți cu **`linie.split(",")`** (sau `";"`). |
| **Prima linie (Header)?** | Nu există header — accesezi direct după numele cheii: `obj.getString("Nume")`. | **ATENȚIE:** Dacă prima linie din `.txt`/`.csv` e capul de tabel (ex. `Nume,Varsta,Oras`), trebuie să sari peste ea! |
| **Conversie tipuri** | `obj.getString(...)`, `Float.parseFloat(...)`, `Integer.parseInt(...)`, `Boolean.parseBoolean(...)` | `valori[0].trim()`, `Float.parseFloat(valori[2].trim())`, `Integer.parseInt(...)`, `Boolean.parseBoolean(...)` |

---

### Codul complet FAȚĂ ÎN FAȚĂ: `ExtractJSON.java` vs. `ExtractCSV.java`

Creezi **una** dintre clase (sau pe cea care îți pică la test): Click dreapta pe pachet -> **New -> Java Class**.

#### 1. Varianta JSON (`ExtractJSON.java`)
*(Adaptat curat după seminarul vostru)*

```java
package ro.ase.semdam_1085; // <-- Pachetul tău

import android.os.AsyncTask;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ExtractJSON extends AsyncTask<URL, Void, String> {

	//partea asta pana la while e exact la fel ca la JSON
    public List<Student> listaObiecte = new ArrayList<>();

    @Override
    protected String doInBackground(URL... urls) {
        HttpURLConnection connection = null;
        
        try {
            connection = (HttpURLConnection) urls[0].openConnection();
            connection.setRequestMethod("GET");
            InputStream ist = connection.getInputStream();
			
			
			InputStreamReader isr = new InputStreamReader(ist);  
			BufferedReader br = new BufferedReader(isr);  
			
			String linie = null;  
			String rezultat="";
	//pana aici e la fel-----------------------
            while ((linie = br.readLine()) != null) 
            {
                rezultat+=linie;
            }
			
			//e exact la fel la CSV dar in loc de apel functie fac direct parsarea
            parsareJSON(rezultat.toString());
        
            return rezultat;
            
        } catch (IOException e) {
            throw new RuntimeException(e);
        } 
    }

    public void parsareJSON(String jsonStr) 
    {
        try {
            // CAZ 1: JSON-ul începe cu acoladă { "studenti": [ ... ] }
            JSONObject jsonObject = new JSONObject(jsonStr);
            JSONArray array = jsonObject.getJSONArray("studenti");
            
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);

                String nume = obj.getString("Nume");
                int varsta = Integer.parseInt(obj.getString("Varsta"));
                float medie = Float.parseFloat(obj.getString("Medie"));
                String facultate = obj.getString("Facultate");
                boolean areBursa = Boolean.parseBoolean(obj.getString("AreBursa"));

                Student student = new Student(nume, varsta, medie, facultate, areBursa);
                listaObiecte.add(student);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

*NOTĂ: Dacă JSON-ul de la test începe DIRECT cu paranteză pătrată `[ { ... } ]`, ștergi 
```Java
JSONObject jsonObject = new JSONObject(jsonStr);
JSONArray array = jsonObject.getJSONArray("studenti");            
```
și scrii doar: 
```Java
JSONArray array = new JSONArray(jsonStr);           
```
#### 2. Varianta CSV / TXT (`ExtractCSV.java`)
*(Exact pentru linkuri de tip `customers.txt`, `students.txt`, `data.csv`)*

```java
package ro.ase.semdam_1085; // <-- Pachetul tău

import android.os.AsyncTask;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ExtractCSV extends AsyncTask<URL, Void, String> {

	//partea asta pana la while e exact la fel ca la JSON
    public List<Student> listaObiecte = new ArrayList<>();
  
    @Override
    protected String doInBackground(URL... urls) {
        HttpURLConnection connection = null;
        
        try {
            connection = (HttpURLConnection) urls[0].openConnection();
            connection.setRequestMethod("GET");
            InputStream ist = connection.getInputStream();

            InputStreamReader isr = new InputStreamReader(ist);  
			BufferedReader br = new BufferedReader(isr); ;
            
            String linie = null;
            String rezultat = "";
    //pana aici e la fel-----------------------
            while ((linie = br.readLine()) != null) 
            {
                if (linie.trim().isEmpty()) continue; // Sărim peste linii goale
                // Spargem linia după separator: "," sau ";"
                String[] valori = linie.split(",");

                // Extragem câmpurile după poziția coloanei: 0, 1, 2, 3, 4
                String nume = valori[0].trim();
                int varsta = Integer.parseInt(valori[1].trim());
                float medie = Float.parseFloat(valori[2].trim());
                String facultate = valori[3].trim();
                boolean areBursa = Boolean.parseBoolean(valori[4].trim());
				
				//creez obiect nou student cu datele extrase
                Student student = new Student(nume, varsta, medie, facultate, areBursa);
                listaObiecte.add(student);

                rezultat += linie + "\n";
            }
            
             return rezultat; 
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        
       
    }
}
```


> [!NOTE]
> **Dacă Android Studio îți subliniază `AsyncTask` cu o linie (deprecated):**
> Nu e eroare, codul **compilează și rulează fără probleme** (așa e și în `MainActivity.java` și `ExtractJSON.java` la seminar).
> Totuși, dacă preferi varianta modernă cu `ExecutorService` + `runOnUiThread` (din `BNRActivity.java`), logica de `HttpURLConnection` și `parsareJSON` / `split(",")` din interior este **100% identică** — doar o pui în `executorService.execute(() -> { ... runOnUiThread(() -> { ... }); });`.

---

## FAZA 4: Umplerea celor 4 acțiuni pas cu pas (`MainActivity.java` și `DespreActivity.java`)

La **Pasul 2.3** am lăsat **4 locuri goale (`// TODO Faza 4`)** în `MainActivity.java` (fie în cele 4 `if`-uri din `onOptionsItemSelected`, fie în cele 4 `setOnClickListener`-uri de la butoane). Acum le completăm **pe rând**, câte una!

### Pasul 4.1 — Pregătești sus în `MainActivity` lista și URL-ul
Deschide **`MainActivity.java`** și, chiar la începutul clasei (lângă `TextView tvRezultate;`, **deasupra** lui `onCreate()`), adaugă aceste două linii:


```java
 List<Student> listaStudenti = new ArrayList<>();
 
 private static final String URL_FISIER = "https://cristianciurea.ase.ro/upload/students.txt";
```

```java
public class MainActivity extends AppCompatActivity {

    TextView tvRezultate; // (deja pus la Pasul 2.3)

    // === ADAUGĂ AICI (deasupra lui onCreate) ===
    // Lista în memorie (aici punem obiectele citite din JSON/CSV înainte de salvare în Room)
    List<Student> listaStudenti = new ArrayList<>();

    // Pune aici URL-ul EXACT din subiectul tău!
    private static final String URL_FISIER = "https://cristianciurea.ase.ro/upload/students.txt";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // ... codul existent din onCreate ...
    }
```

---

### Pasul 4.2 — Cerința 4: „Încarcă fișier” (înlocuiești primul `// TODO`)
1. **În primul `if` (Varianta A - Meniu) SAU primul `setOnClickListener` (Varianta B - Butoane)**, ștergi `Toast`-ul provizoriu și scrii: **`actiuneIncarcaFisier();`**.
```java
//-------------VARIANTA A---------------------

if (id == R.id.opt_incarca_fisier) 
{
    Toast.makeText(this,"Click Încarcă fișier",Toast.LENGTH_SHORT).show();        
	actiuneIncarcaFisier();
			
    return true;
}

//-------------VARIANTA B---------------------

//declar functii poentru butoane
btnIncarcaFisier.setOnClickListener(v -> { 

	Toast.makeText(this, "Click Încarcă fișier", Toast.LENGTH_SHORT).show();
    actiuneIncarcaFisier();
    
    });  
```
1. **Jos în `MainActivity.java`**, sub `onCreate` / `onOptionsItemSelected` (dar **înainte** de ultima acoladă `}` a clasei), adaugi metoda `actiuneIncarcaFisier()` *(dacă la test ai **JSON**, folosești `ExtractJSON` în loc de `ExtractCSV`!)*:

```java
    // ... metodele existente (onCreate / onOptionsItemSelected) ...

    // === ADAUGĂ AICI (în clasă, înainte de ultima acoladă }) ===
    private void actiuneIncarcaFisier() {
        // Pentru JSON schimbi ExtractCSV cu ExtractJSON!
        ExtractCSV task = new ExtractCSV() {
            ProgressDialog progressDialog;

            @Override
            protected void onPreExecute() {
                progressDialog = new ProgressDialog(MainActivity.this);
                progressDialog.setMessage("Se încarcă datele...");
                progressDialog.show();
            }

            @Override
            protected void onPostExecute(String s) {
                if (progressDialog != null && progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }

                listaStudenti.clear();
                listaStudenti.addAll(this.listaObiecte);

                Toast.makeText(getApplicationContext(),
                        "Au fost încărcate " + listaStudenti.size() + " elemente!",
                        Toast.LENGTH_LONG).show();
            }
        };

        try {
            task.execute(new URL(URL_FISIER));
        } catch (MalformedURLException e) {
            Toast.makeText(this, "URL invalid!", Toast.LENGTH_SHORT).show();
        }
    }

} // <-- Ultima acoladă a clasei MainActivity
```

---

### Pasul 4.3 — Cerința 5: „Salvează date” (înlocuiești al doilea `// TODO`)
1. **În al doilea `if` / al doilea `setOnClickListener`**, ștergi `Toast`-ul provizoriu și scrii: **`actiuneSalveazaDate();`**. ASEMANATOR CU:

```java
//-------------VARIANTA A---------------------

if (id == R.id.opt_incarca_fisier) 
{
    Toast.makeText(this,"Click Încarcă fișier",Toast.LENGTH_SHORT).show();        
	actiuneIncarcaFisier();
			
    return true;
}

//-------------VARIANTA B---------------------

//declar functii poentru butoane
btnIncarcaFisier.setOnClickListener(v -> { 

	Toast.makeText(this, "Click Încarcă fișier", Toast.LENGTH_SHORT).show();
    actiuneIncarcaFisier();
    
    });  
```
1. **Sub `actiuneIncarcaFisier()`** (tot înainte de ultima acoladă `}` a clasei `MainActivity`), adaugi:

```java
    private void actiuneSalveazaDate() {
        if (listaStudenti.isEmpty()) {
            Toast.makeText(getApplicationContext(),
                    "Lista este goală! Încărcați mai întâi fișierul.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        StudentiDB database = StudentiDB.getInstanta(getApplicationContext());
        database.getStudentDao().insert(listaStudenti);

        Toast.makeText(getApplicationContext(),
                "Au fost salvate " + listaStudenti.size() + " elemente în baza de date!",
                Toast.LENGTH_LONG).show();
    }
```

---

### Pasul 4.4 — Cerința 6: „Încarcă date” (înlocuiești al treilea `// TODO`)
1. **În al treilea `if` / al treilea `setOnClickListener`**, ștergi `Toast`-ul provizoriu și scrii: **`actiuneIncarcaDate();`**. ANALOG 
2. **Sub `actiuneSalveazaDate()`** (tot înainte de ultima acoladă `}` a clasei `MainActivity`), adaugi:

```java
    private void actiuneIncarcaDate() {
        StudentiDB database = StudentiDB.getInstanta(getApplicationContext());

        // --> Alege interogarea potrivită cerinței de la test:
// VARIANTA 1 (Sortare):
List<Student> listaDinDB = database.getStudentDao().getAllSortedByMedieDesc();

// VARIANTA 2 (Filtrare după criteriu):
List<Student> listaDinDB = database.getStudentDao().getByFacultate("CSIE");

// CAZ A: Dacă ai TextView în layout:----------------------
        if (listaDinDB.isEmpty()) {
            tvRezultate.setText("Nu există înregistrări care să corespundă criteriului.");
            return;
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (Student student : listaDinDB) {
            stringBuilder.append(student.toString()).append("\n\n");
        }
        tvRezultate.setText(stringBuilder.toString());
        
// CAZ B: Dacă subiectul cere ListView în loc de TextView:
        ArrayAdapter<Student> adapter = new ArrayAdapter<>(
                getApplicationContext(),
                android.R.layout.simple_list_item_1,
                listaDinDB
        );
        
        listView.setAdapter(adapter);
        
    }
```

---

### Pasul 4.5 — Cerința 7: „Despre / Statistică” (înlocuiești al patrulea `// TODO`)
1. **În al patrulea `if` / al patrulea `setOnClickListener`**, ștergi `Toast`-ul provizoriu și scrii: **`actiuneDespre();`**. ANALOG 
2. **Sub `actiuneIncarcaDate()`** (tot înainte de ultima acoladă `}` a clasei `MainActivity`), adaugi:

```java
    private void actiuneDespre() {
        Intent intent = new Intent(MainActivity.this, DespreActivity.class);
        startActivity(intent);
    }
```
### Pasul 4.6 — Codul complet `DespreActivity.java` (Statistică din DB / Despre)
Pentru cerința 7 din Modelul 1: *„Se va deschide activitatea dedicată în care se afișează într-un control `TextView` numărul de clienți/studenți din baza de date care îndeplinesc o condiție la alegere.”*

```java
package ro.ase.semdam_1085; // <-- Pachetul tău

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DespreActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_despre);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Titlul activității
        setTitle("Despre");

        TextView tvStatistica = findViewById(R.id.tvStatistica);

        // Interogăm baza de date Room pentru statistică
        // IMPORTANT (din InfoTest2.txt): Folosește SELECT COUNT(*) din DAO, NU .size() pe lista din memorie!
        StudentiDB database = StudentiDB.getInstanta(getApplicationContext());
        int totalStudenti = database.getStudentDao().getCountTotal();
        int nrStudentiPromovati = database.getStudentDao().countByMedieMinima(5.0f);

        String mesaj = "Aplicație realizată de: Popescu Ion\n" +
                "Grupa: 1085\n\n" +
                "Total înregistrări în BD (COUNT *): " + totalStudenti + "\n" +
                "Număr studenți cu media >= 5: " + nrStudentiPromovati;

        tvStatistica.setText(mesaj);
    }
}
```
### Codul Complet Main

```java
package ro.ase.semdam_1085; // <-- Pachetul tău

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    List<Student> listaStudenti = new ArrayList<>();
    TextView tvRezultate;
    private static final String URL_FISIER = "https://cristianciurea.ase.ro/upload/students.txt";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setTitle("Proba practică II (Popescu Ion)");
        tvRezultate = findViewById(R.id.tvRezultate);

// DOAR PENTRU VARIANTA B (4 BUTOANE) - decomentează dacă ai butoane
        Button btnIncarcaFisier = findViewById(R.id.btnIncarcaFisier);
        Button btnSalveazaDate = findViewById(R.id.btnSalveazaDate);
        Button btnIncarcaDate = findViewById(R.id.btnIncarcaDate);
        Button btnDespre = findViewById(R.id.btnDespre);

        btnIncarcaFisier.setOnClickListener(v -> actiuneIncarcaFisier());
        btnSalveazaDate.setOnClickListener(v -> actiuneSalveazaDate());
        btnIncarcaDate.setOnClickListener(v -> actiuneIncarcaDate());
        btnDespre.setOnClickListener(v -> actiuneDespre());

    }

    // DOAR PENTRU VARIANTA A (MENIU) - șterge dacă ai 4 Butoane:
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.meniu_principal, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.opt_incarca_fisier) {
            actiuneIncarcaFisier();
            return true;
        } else if (id == R.id.opt_salveaza_date) {
            actiuneSalveazaDate();
            return true;
        } else if (id == R.id.opt_incarca_date) {
            actiuneIncarcaDate();
            return true;
        } else if (id == R.id.opt_despre) {
            actiuneDespre();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void actiuneIncarcaFisier() {
        ExtractCSV task = new ExtractCSV() {
            ProgressDialog progressDialog;
            @Override
            protected void onPreExecute() {
                progressDialog = new ProgressDialog(MainActivity.this);
                progressDialog.setMessage("Se încarcă datele...");
                progressDialog.show();
            }
            @Override
            protected void onPostExecute(String s) {
                if (progressDialog != null && progressDialog.isShowing()) progressDialog.dismiss();
                listaStudenti.clear();
                listaStudenti.addAll(this.listaExtrasa);
                Toast.makeText(getApplicationContext(),
                        "Au fost încărcate " + listaStudenti.size() + " elemente!",
                        Toast.LENGTH_LONG).show();
            }
        };
        try {
            task.execute(new URL(URL_FISIER));
        } catch (MalformedURLException e) {
            Toast.makeText(this, "URL invalid!", Toast.LENGTH_SHORT).show();
        }
    }

    private void actiuneSalveazaDate() {
        if (listaStudenti.isEmpty()) {
            Toast.makeText(getApplicationContext(),
                    "Lista este goală! Încărcați mai întâi fișierul.", Toast.LENGTH_SHORT).show();
            return;
        }
        StudentiDB database = StudentiDB.getInstanta(getApplicationContext());
        database.getStudentDao().insert(listaStudenti);
        Toast.makeText(getApplicationContext(),
                "Au fost salvate " + listaStudenti.size() + " elemente în baza de date!",
                Toast.LENGTH_LONG).show();
    }

    private void actiuneIncarcaDate() {
        StudentiDB database = StudentiDB.getInstanta(getApplicationContext());
        List<Student> listaDinDB = database.getStudentDao().getByFacultate("CSIE");
        if (listaDinDB.isEmpty()) {
            tvRezultate.setText("Nu există înregistrări care să corespundă criteriului.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Student st : listaDinDB) {
            sb.append(st.toString()).append("\n\n");
        }
        tvRezultate.setText(sb.toString());
    }

    private void actiuneDespre() {
        startActivity(new Intent(MainActivity.this, DespreActivity.class));
    }
}
```



### Bonus din notițele tale (`AlertDialog` la click pe o opțiune din meniu)
Dacă la test (sau în exercițiul de casă din notițe) cere să afișezi numărul de înregistrări dintr-o tabelă într-un **`AlertDialog`**:

```java
StudentiDB database = StudentiDB.getInstanta(getApplicationContext());
int nrInregistrari = database.getStudentDao().getCountTotal(); // Cu SELECT COUNT(*)!

new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this)
        .setTitle("Statistică")
        .setMessage("Numărul de înregistrări din tabelă este: " + nrInregistrari)
        .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
        .show();
```

---

## FAZA 5: Rulare și Verificare în Android Studio

### 1. Cum rulezi și testezi aplicația pas cu pas
1. Apasă butonul verde **Run ▶** (sau `Shift + F10`) ca să pornești emulatorul.
2. Verifică **titlul de sus** (*„Proba practică II (...)”*).
3. Apasă **Încarcă fișier** -> trebuie să apară `ProgressDialog` scurt și apoi **Toast**-ul cu numărul de elemente încărcate.
4. Apasă **Salvează date** -> trebuie să apară **Toast**-ul cu numărul de elemente salvate.
5. Apasă **Încarcă date** -> trebuie să apară în `TextView` înregistrările **sortate** sau **filtrate**.
6. Apasă **Despre** (sau **Statistică**) -> trebuie să se deschidă a doua activitate cu titlul `Despre` și să afișeze statistica din BD.

### 2. Cum verifici Baza de Date vizual (exact din notițele tale!)
1. **App Inspection (cea mai rapidă metodă):**
   - Meniul de sus: **View -> Tool Windows -> App Inspection**.
   - Alege tab-ul **Database Inspector**.
   - În stânga vei vedea `studenti.db` -> tabela `studenti` -> **dublu click** pe ea ca să vezi toate rândurile salvate în timp real!
2. **Device Explorer (să vezi fișierul fizic `.db`):**
   - Meniul de sus: **View -> Tool Windows -> Device Explorer**.
   - Navighează la: `data` -> `data` -> `<numele_pachetului_tău>` -> `databases` -> acolo sunt fișierele `studenti.db`.

---
## FAZA 6: Scurtături (Shortcuts) & Tips & Tricks pentru Test în Android Studio
### 1. Cele mai utile scurtături de tastatură (Windows)

| Scurtătură | Ce face | Când o folosești la test |
| --- | --- | --- |
| `Ctrl + O` | Override Methods | Generezi instant `onCreateOptionsMenu`, `onOptionsItemSelected`, `doInBackground`, `onPreExecute`, `onPostExecute`. |
| `Alt + Insert` | Generate... | Generezi în 3 secunde `Constructor`, `Getter and Setter` și `toString()` în clasa Model (`Student`/`Client`). |
| `Alt + Enter` | Quick Fix / Import | Când ceva e roșu (`Menu`, `URL`, `JSONObject`) face `import` automat; când cere excepție îți pune automat `try / catch`. |
| `Ctrl + Alt + L` | Reformat Code | Îți aliniază frumos toate acoladele și indentarea (merge atât în `.java`, cât și în `.xml`). |
| `Ctrl + D` | Duplicate Line | Duplică linia curentă (super rapid când scrii cele 4 butoane, cele 4 `<item>` din meniu sau câmpurile JSON). |
| `Ctrl + /` | Comment / Uncomment | Comentează sau decomentează rapid o linie sau un bloc selectat. |
| `Ctrl + Click` | Go to Declaration | Dai click cu `Ctrl` pe `R.id.tvRezultate` sau `R.layout.activity_main` și te duce direct în XML. |
| `Shift + Shift` | Search Everywhere | Găsești instant orice fișier (`themes.xml`, `AndroidManifest.xml`) fără să îl cauți prin foldere. |
| `Shift + F10` | Run App | Pornește aplicația pe emulator. |
### 2. Scurtături de tip „Live Templates” (scrii cuvântul + `Tab` sau `Enter`)
- **`fori` + `Tab`** -> generează `for (int i = 0; i < ; i++)` (ideal pentru `JSONArray`).
- **`iter` + `Tab`** -> generează `for (Student st : lista)` (ideal pentru afișarea în `TextView`).
- **`Toast` + `Enter`** -> îți scrie scheletul pentru `Toast.makeText(this, "", Toast.LENGTH_SHORT).show();`.
- **`psf` + `Tab`** -> `public static final` (pentru constante gen `URL_FISIER`).
### 3. Tips & Tricks de supraviețuire la test

1. **Primul lucru la test: deschide URL-ul în browser.** Vezi imediat dacă e JSON sau CSV, ce nume au cheile/coloanele, dacă prima linie din CSV e header și dacă separatorul e `,` sau `;`.
2. **Dacă crapă aplicația, nu ghici — uită-te în Logcat:** Jos în stânga -> **Logcat** -> caută textul roșu (`FATAL EXCEPTION` / `Caused by:`). Primul link albastru din eroare îți arată **exact fișierul și linia** unde a crăpat.
3. **Atenție la `.show()` și `.execute()`:** Două greșeli clasice când te grăbești — scrii `Toast.makeText(...)` fără **`.show()`** la final, sau creezi `ExtractCSV task = ...` fără **`task.execute(...)`**.
4. **Resetare rapidă a bazei de date în timpul testării:** Dacă apeși de mai multe ori pe *Salvează date* și vrei o BD curată de la zero, dai **Uninstall** aplicației de pe emulator (click lung pe iconița aplicației -> *App info* -> *Uninstall*) și apoi **Run** din nou.
5. **Nu închide emulatorul între rulări:** Lasă emulatorul pornit și apasă doar `Shift + F10` (sau butonul *Apply Changes / Rerun*) — economisești foarte mult timp.
## Checklist rapid de erori frecvente (dacă nu merge ceva la test!)

| Simptom | Cauza probabilă | Rezolvare rapidă |
| :--- | :--- | :--- |
| **Nu apare meniul sau titlul sus** | Tema are `.NoActionBar` | În `themes.xml` schimbă părintele în `Theme.MaterialComponents.DayNight.DarkActionBar`. |
| **Aplicația crapă la „Încarcă fișier”** | Lipsește permisiunea de Internet | Adaugă `<uses-permission android:name="android.permission.INTERNET" />` în `AndroidManifest.xml`. |
| **Aplicația se încarcă cu `0` elemente din CSV** | Separator greșit (`,` vs `;`) sau prima linie e header | Deschide linkul în browser și verifică separatorul și dacă prima linie are nume de coloane. |
| **Eroare la compilare în Room (`cannot find getter/constructor`)** | Ai 2 constructori fără `@Ignore` sau lipsește un getter/setter | Pune `@Ignore` pe constructorul gol și generează getteri/setteri pentru **toate** câmpurile (inclusiv `id`). |
| **Aplicația crapă imediat la pornire (`NullPointerException` pe `findViewById(R.id.main)`)** | Layout-ul rădăcină nu are `android:id="@+id/main"` | Adaugă `android:id="@+id/main"` pe tag-ul principal din `activity_main.xml` și `activity_despre.xml`. |
