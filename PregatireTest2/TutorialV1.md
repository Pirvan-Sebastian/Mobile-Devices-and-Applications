 # Ghid Complet Pas cu Pas — Rezolvarea Subiectului de Test (Android Studio / DAM)

Acest tutorial este construit ca un **plan de execuție cap-coadă**, ca pentru cineva care vrea să știe exact **în ce fișier intră**, **ce trage cu drag & drop**, **ce cod scrie** și **de ce**.

> [!TIP]
> **Strategia de test (ordinea optimă de rezolvare):**
> 1. **Faza 0:** Creezi proiectul + adaugi permisiunea de Internet și librăria Room (ca să se descarce Gradle din prima).
> 2. **Faza 1:** Creezi **Modelul & Baza de date Room** (`Student` / `Client`, `DateConverter`, `DAO`, `Database`).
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

Vom crea pe rând 4 fișiere (3 dacă nu ai câmp de tip `Date`):

### Pasul 1.1 — Clasa Entitate (ex. `Student.java` sau `Client.java`)
> [!TIP]
> **Cum știi ce câmpuri să pui în clasă?**
> Deschizi linkul din subiect în browser (ex. `https://cristianciurea.ase.ro/upload/customers.txt` sau JSON-ul) și te uiți la coloane/chei.
> Exemplu de seminar (`Student`): `nume` (String), `dataNasterii` (Date), `medie` (float), `facultate` (String), `areBursa` (boolean).
> Dacă la test primești `Client` (ex. `nume`, `varsta`, `email`, `sold`), aplici **exact aceleași reguli**, doar schimbi numele clasei și câmpurile!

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
import java.util.Date;

@Entity(tableName = "studenti") // Numele tabelei în baza de date
public class Student implements Serializable {

    @PrimaryKey(autoGenerate = true) // Cheie primară generată automat (1, 2, 3...)
    private int id;

    private String nume;
    private Date dataNasterii;
    private float medie;
    private String facultate;
    private boolean areBursa;

    // Room are voie să vadă UN SINGUR constructor.
    // Dacă avem nevoie și de constructor fără parametri, punem @Ignore!
    @Ignore
    public Student() {
    }

    // Constructorul principal folosit de Room și de noi la parsare (FĂRĂ id!)
    public Student(String nume, Date dataNasterii, float medie, String facultate, boolean areBursa) {
        this.nume = nume;
        this.dataNasterii = dataNasterii;
        this.medie = medie;
        this.facultate = facultate;
        this.areBursa = areBursa;
    }

    // Getteri și Setteri (generați cu Alt+Insert)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public Date getDataNasterii() { return dataNasterii; }
    public void setDataNasterii(Date dataNasterii) { this.dataNasterii = dataNasterii; }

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
                ", dataNasterii=" + dataNasterii +
                ", medie=" + medie +
                ", facultate='" + facultate + '\'' +
                ", areBursa=" + areBursa +
                '}';
    }
}
```

---

### Pasul 1.2 — Clasa `DateConverter.java` (DOAR dacă entitatea ta are câmp `Date`!)
SQLite/Room nu știe să salveze direct obiecte `java.util.Date` — le transformă în `Long` (milisecunde) și înapoi.
> *(Dacă la test entitatea are doar `String`, `int`, `float`/`double`, `boolean`, poți sări peste acest fișier și peste linia `@TypeConverters` din DB!)*

1. Click dreapta pe pachet -> **New -> Java Class** -> `DateConverter`.

```java
package ro.ase.semdam_1085; // <-- Pachetul tău

import androidx.room.TypeConverter;
import java.util.Date;

public class DateConverter {
    @TypeConverter
    public Date fromTimeStamp(Long value) {
        return value == null ? null : new Date(value);
    }

    @TypeConverter
    public Long dateToTimeStamp(Date date) {
        if (date == null)
            return null;
        else
            return date.getTime();
    }
}
```

---

### Pasul 1.3 — Interfața DAO (`StudentDAO.java`)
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

### Pasul 1.4 — Clasa Bazei de Date (`StudentiDB.java`)
Această clasă arată **mereu la fel** indiferent de proiect (schimbi doar numele clasei Entitate, numele fișierului `.db` și numele metodei DAO).

1. Click dreapta pe pachet -> **New -> Java Class** -> scrie `StudentiDB` -> Enter.

```java
package ro.ase.semdam_1085; // <-- Pachetul tău

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

// entities = {ClasaTa.class}
// version = 1 (dacă modifici câmpurile entității mai târziu, mărești version la 2)
@Database(entities = {Student.class}, version = 1, exportSchema = false)
@TypeConverters({DateConverter.class}) // Șterge linia asta dacă NU folosești Date!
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

> [!NOTE]
> **Răspuns la întrebarea din notițele tale (`//De ce nu fac instanta de DB global in Main-- de cautat?`):**
> Pentru că `getInstanta(getApplicationContext())` este un **Singleton** (`if (instanta == null)`), el creează conexiunea o singură dată și o poți accesa din **orice activitate** (`MainActivity`, `DespreActivity` etc.) fără să o pasezi prin `Intent` și fără să riști memory leak-uri pe `Activity` (folosești `getApplicationContext()`).

---

## FAZA 2: Crearea Activităților și a Interfeței (Drag & Drop + XML)

### Pasul 2.1 — Creează a doua activitate (`DespreActivity`)
1. În panoul din stânga, click dreapta pe pachet (`ro.ase....`) -> **New -> Activity -> Empty Views Activity**.
2. La **Activity Name** scrie: `DespreActivity` (layout-ul se va genera automat `activity_despre.xml`).
3. Apasă **Finish**.

### Pasul 2.2 — Setează titlurile celor două activități
Cerința din ambele subiecte: *„Creați două activități cu titlurile: `Proba practică II ([Nume și prenume student])` și `Despre`.”*

Ai **două metode** (poți folosi metoda 1 în `AndroidManifest.xml`, sau metoda 2 direct în Java cu `setTitle(...)` — cel mai sigur e să le pui în `Manifest`, iar dacă vrei să fii 100% sigur, pui și `setTitle(...)` în `onCreate()`):

**În `app/manifests/AndroidManifest.xml`:**
```xml
        <activity
            android:name=".DespreActivity"
            android:label="Despre"
            android:exported="false" />

        <activity
            android:name=".MainActivity"
            android:label="Proba practică II (Popescu Ion)"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
```
*(Și în Java, prima linie după `setContentView(...)` în `MainActivity.onCreate`: `setTitle("Proba practică II (Popescu Ion)");`, iar în `DespreActivity.onCreate`: `setTitle("Despre");` — așa nu ai cum să greșești!)*

---

### Pasul 2.3 — Interfața pentru `MainActivity` (`activity_main.xml`): MENIU vs. 4 BUTOANE

În funcție de ce îți pică la subiect (Cerința 3), ai una dintre cele două variante de mai jos:

| Criteriu | VARIANTA A: Meniu principal (Model 1) | VARIANTA B: 4 Butoane pe ecran (Model 2) |
| :--- | :--- | :--- |
| **Unde sunt acțiunile?** | În bara de sus (`⋮` / Options Menu) definite în `res/menu/meniu_principal.xml` | 4 obiecte `Button` așezate sus în `activity_main.xml` |
| **Cum arată `activity_main.xml`?** | Doar un `ScrollView` + `TextView` care ocupă **tot ecranul** | Sus 4 `Button` (2 rânduri x 2 coloane sau 1 coloană), iar dedesubt `ScrollView` + `TextView` pe **tot spațiul rămas** |
| **Unde scrii codul la click?** | În metoda `onOptionsItemSelected(@NonNull MenuItem item)` din `MainActivity.java` | În `btn.setOnClickListener(...)` din `onCreate()` în `MainActivity.java` |

---

#### VARIANTA A: Cum faci MENIUL PRINCIPAL + `TextView` pe tot ecranul

##### A1. Crearea fișierului de meniu (`res/menu/meniu_principal.xml`)
1. Click dreapta pe folderul **`res`** -> **New -> Android Resource Directory**.
2. La **Resource type** alege **`menu`** -> OK. (Se creează folderul `res/menu`).
3. Click dreapta pe folderul **`menu`** -> **New -> Menu Resource File** -> scrie `meniu_principal` -> OK.
4. Jos în editorul fișierului poți alege tab-ul **Design** (Drag & Drop) sau **Code**:
   - **Cu Drag & Drop (tab Design):**
     - Din **Palette**, trage **`Menu Item`** de **4 ori** în Component Tree (sau pe telefon).
     - Selectează fiecare `item` pe rând și în panoul din dreapta (**Attributes**) completează:
       1. `id`: `opt_incarca_fisier` | `title`: `Încarcă fișier`
       2. `id`: `opt_salveaza_date` | `title`: `Salvează date`
       3. `id`: `opt_incarca_date` | `title`: `Încarcă date`
       4. `id`: `opt_despre` | `title`: `Despre` *(sau `Statistică` dacă așa scrie în subiect!)*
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

##### A2. Layout-ul `activity_main.xml` (Varianta A — doar `TextView` pe tot ecranul)
1. Deschide `app/res/layout/activity_main.xml`.
2. **Cu Drag & Drop (tab Design):**
   - Dacă există un `TextView` implicit („Hello World”), selectează-l și **păstrează-l** (sau șterge-l și trage un `ScrollView` + în el un `TextView` dacă vrei să poți derula când sunt multe date!).
   - Cel mai simplu cu Drag & Drop în `ConstraintLayout`:
     1. Din **Palette -> Containers**, trage un **`ScrollView`** pe ecran.
     2. Din **Attributes**, la `ScrollView`, apasă pe cele 4 `+` din widget-ul **Constraint Widget** (Sus=0, Jos=0, Stânga=0, Dreapta=0) ca să îl legi de toate cele 4 margini ale ecranului.
     3. Setează `layout_width` = **`0dp` (match_constraint)** și `layout_height` = **`0dp` (match_constraint)** -> acum ocupă **100% din suprafața disponibilă**!
     4. În interiorul lui `ScrollView` se creează automat un `LinearLayout`; trage în el un **`TextView`** (din **Palette -> Text**), pune-i `id` = **`tvRezultate`**, `layout_width` = `match_parent`, `layout_height` = `wrap_content`, `text` = `""` (gol).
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

---

#### VARIANTA B: Cum faci 4 BUTOANE + `TextView` pe restul spațiului

1. Deschide `app/res/layout/activity_main.xml`.
2. **Cu Drag & Drop (tab Design):**
   - Șterge `TextView`-ul „Hello World” dacă există.
   - Cel mai rapid ca să nu te chinui cu 16 constrângeri în `ConstraintLayout`:
     1. Din **Palette -> Layouts**, trage un **`LinearLayout (vertical)`** pe ecran și leagă-l de toate 4 marginile (`0dp` x `0dp`) — **SAU** schimbă direct rădăcina în `LinearLayout` vertical.
     2. Dacă vrei 2 butoane pe rând (arătă super curat):
        - Trage un **`LinearLayout (horizontal)`** (`layout_width="match_parent"`, `layout_height="wrap_content"`). Trage în el 2 **`Button`** (`btnIncarcaFisier` și `btnSalveazaDate`), fiecare cu `layout_width="0dp"` și `layout_weight="1"`.
        - Trage al doilea **`LinearLayout (horizontal)`** (`match_parent`, `wrap_content`). Trage în el alte 2 **`Button`** (`btnIncarcaDate` și `btnDespre`), tot cu `0dp` și `layout_weight="1"`.
     3. Dedesubt trage un **`ScrollView`** (`layout_width="match_parent"`, `layout_height="0dp"`, `layout_weight="1"`) — **`layout_weight="1"` pe un LinearLayout vertical face exact ce cere subiectul: ocupă întreaga suprafață rămasă disponibilă!**
     4. În `ScrollView`, pe `TextView`-ul din interior, setează `id` = **`tvRezultate`**.
   - **Cod complet (`activity_main.xml` pentru Varianta B):**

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

> [!TIP]
> Observă că în `MainActivity.java`, linia:
> `ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), ...)`
> caută id-ul `R.id.main`. Atât în Varianta A cât și în Varianta B am păstrat `android:id="@+id/main"` pe layout-ul rădăcină, deci nu vei primi `NullPointerException`!

---

#### Ce faci dacă subiectul îți cere **`ListView`** în loc de **`TextView`**? (conform `InfoTest2.txt`)
Este chiar mai simplu cu Drag & Drop (nu ai nevoie de `ScrollView`, pentru că `ListView` are scroll automat!):
1. În **Design**, în loc de `ScrollView + TextView`, tragi din **Palette -> Legacy -> `ListView`** (atât în `ConstraintLayout` cu `0dp x 0dp`, cât și în `LinearLayout` cu `layout_height="0dp"` și `layout_weight="1"`).
2. Îi pui `id` = **`listView`**.
3. În XML va arăta așa (exemplu pentru Varianta A - cu Meniu; pentru Varianta B o pui sub cele 2 rânduri de butoane):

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

Aceasta este partea cea mai importantă a testului. În Android **nu ai voie să faci cereri de rețea pe firul principal (UI Thread)**, altfel primești `NetworkOnMainThreadException`. De aceea extindem `AsyncTask<URL, Void, String>` (exact ca în [ExtractJSON.java](file:///c:/Users/sebip/Desktop/DAMTest2/ExtractJSON.java) de la seminar!).

### Tabel Comparativ: JSON vs. CSV / TXT

| Aspect | Citire din **JSON** | Citire din **CSV / TXT** |
| :--- | :--- | :--- |
| **Cum arată fișierul sursă?** | `{ "studenti": [ { "Nume": "Ion", "Medie": "9.5" }, ... ] }` *(sau direct `[ { ... } ]`)* | Linii de text separate prin virgulă `,` (sau `;`):<br>`Ion Popescu,05/12/2002,9.5,CSIE,true` |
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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExtractJSON extends AsyncTask<URL, Void, String> {

    public List<Student> listaExtrasa = new ArrayList<>();

    @Override
    protected String doInBackground(URL... urls) {
        HttpURLConnection connection = null;
        StringBuilder rezultat = new StringBuilder();
        try {
            connection = (HttpURLConnection) urls[0].openConnection();
            connection.setRequestMethod("GET");
            InputStream ist = connection.getInputStream();

            BufferedReader br = new BufferedReader(new InputStreamReader(ist));
            String linie;
            while ((linie = br.readLine()) != null) {
                rezultat.append(linie);
            }
            br.close();

            parsareJSON(rezultat.toString());
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (connection != null) connection.disconnect();
        }
        return rezultat.toString();
    }

    public void parsareJSON(String jsonStr) {
        try {
            // CAZ 1: JSON-ul începe cu acoladă { "studenti": [ ... ] }
            JSONObject jsonObject = new JSONObject(jsonStr);
            JSONArray array = jsonObject.getJSONArray("studenti");

            // NOTĂ: Dacă JSON-ul de la test începe DIRECT cu paranteză pătrată [ { ... } ],
            // ștergi cele 2 linii de mai sus și scrii doar:
            // JSONArray array = new JSONArray(jsonStr);

            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);

                String nume = obj.getString("Nume");
                Date dataNasterii = sdf.parse(obj.getString("DataNasterii"));
                float medie = Float.parseFloat(obj.getString("Medie"));
                String facultate = obj.getString("Facultate");
                boolean areBursa = Boolean.parseBoolean(obj.getString("AreBursa"));

                Student student = new Student(nume, dataNasterii, medie, facultate, areBursa);
                listaExtrasa.add(student);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExtractCSV extends AsyncTask<URL, Void, String> {

    public List<Student> listaExtrasa = new ArrayList<>();

    @Override
    protected String doInBackground(URL... urls) {
        HttpURLConnection connection = null;
        StringBuilder rezultat = new StringBuilder();
        try {
            connection = (HttpURLConnection) urls[0].openConnection();
            connection.setRequestMethod("GET");
            InputStream ist = connection.getInputStream();

            BufferedReader br = new BufferedReader(new InputStreamReader(ist));
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);

            String linie;
            boolean estePrimaLinie = true; // Folositor dacă fișierul are header pe linia 1

            while ((linie = br.readLine()) != null) {
                if (linie.trim().isEmpty()) continue; // Sărim peste linii goale

                // DACĂ fișierul are header pe prima linie (ex: "Nume,Data,Medie,..."),
                // lăsăm acest if. Dacă NU are header, ștergem aceste 4 linii!
                if (estePrimaLinie) {
                    estePrimaLinie = false;
                    // Truc: sărim peste prima linie doar dacă pare text de header, sau mereu dacă știm sigur că are header:
                    if (linie.toLowerCase().contains("nume")) continue;
                }

                // Spargem linia după separator: "," sau ";" (verifică în browser cum arată fișierul!)
                String[] valori = linie.split(",");

                // Extragem câmpurile după poziția coloanei: 0, 1, 2, 3, 4
                String nume = valori[0].trim();
                Date dataNasterii = sdf.parse(valori[1].trim());
                float medie = Float.parseFloat(valori[2].trim());
                String facultate = valori[3].trim();
                boolean areBursa = Boolean.parseBoolean(valori[4].trim());

                Student student = new Student(nume, dataNasterii, medie, facultate, areBursa);
                listaExtrasa.add(student);

                rezultat.append(linie).append("\n");
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (connection != null) connection.disconnect();
        }
        return rezultat.toString();
    }
}
```

> [!WARNING]
> **3 lucruri de verificat OBLIGATORIU când deschizi linkul din subiect în browser:**
> 1. **Separatorul CSV:** Este virgulă `,` sau punct și virgulă `;`? Schimbi `linie.split(",")` în `linie.split(";")` dacă e `;`.
> 2. **Formatul datei (dacă există dată):** Dacă în fișier e `2002-05-12`, pui `"yyyy-MM-dd"`. Dacă e `12.05.2002`, pui `"dd.MM.yyyy"`. Dacă e `05/12/2002`, pui `"MM/dd/yyyy"`.
> 3. **Valoarea booleană (dacă există):** Dacă în fișier scrie `"DA"`/`"NU"` în loc de `true`/`false`, scrii: `boolean areBursa = valori[4].trim().equalsIgnoreCase("DA");`.

> [!NOTE]
> **Dacă Android Studio îți subliniază `AsyncTask` cu o linie (deprecated):**
> Nu e eroare, codul **compilează și rulează fără probleme** (așa e și în `MainActivity.java` și `ExtractJSON.java` la seminar).
> Totuși, dacă preferi varianta modernă cu `ExecutorService` + `runOnUiThread` (din `BNRActivity.java`), logica de `HttpURLConnection` și `parsareJSON` / `split(",")` din interior este **100% identică** — doar o pui în `executorService.execute(() -> { ... runOnUiThread(() -> { ... }); });`.

---

## FAZA 4: Legarea totului în `MainActivity.java` și `DespreActivity.java`

### Pasul 4.1 — Logica comună pentru cele 4 acțiuni
Indiferent dacă folosești **Meniu (Varianta A)** sau **4 Butoane (Varianta B)**, cele 4 metode/acțiuni fac exact același lucru:

1. **Încarcă fișier** (`actionIncarcaFisier()`):
   - Pornește `ExtractJSON` sau `ExtractCSV` cu URL-ul din subiect.
   - În `onPostExecute`: golește lista veche (`listaElemente.clear()`), adaugă elementele extrase (`listaElemente.addAll(listaExtrasa)`) și afișează `Toast` cu `listaElemente.size()`.
2. **Salvează date** (`actionSalveazaDate()`):
   - Verifică dacă lista nu e goală.
   - Ia instanța BD: `StudentiDB db = StudentiDB.getInstanta(getApplicationContext());`.
   - Inserează lista: `db.getStudentDao().insert(listaElemente);`.
   - Afișează `Toast` cu numărul de elemente salvate (`listaElemente.size()`).
3. **Încarcă date** (`actionIncarcaDate()`):
   - Ia instanța BD: `StudentiDB db = StudentiDB.getInstanta(getApplicationContext());`.
   - **Alegi interogarea din DAO în funcție de subiect:**
     - **Model 1 (Sortare):** `List<Student> rezultate = db.getStudentDao().getAllSortedByMedieDesc();`
     - **Model 2 (Filtrare):** `List<Student> rezultate = db.getStudentDao().getByMedieMinima(5.0f);`
   - Construiești un `StringBuilder` cu `.toString()` și îl pui în `tvRezultate.setText(sb.toString());`.
4. **Despre / Statistică** (`actionDespre()`):
   - Deschide `DespreActivity` cu `Intent`:
     `startActivity(new Intent(MainActivity.this, DespreActivity.class));`

---

### Pasul 4.2 — Codul complet `MainActivity.java` (Varianta A vs. Varianta B)

Mai jos ai **codul complet pentru `MainActivity.java`**. Folosește bucata de **Meniu** dacă ai Varianta A, sau bucata de **Butoane** dacă ai Varianta B (am pus comentarii clare acolo unde diferă!).

```java
package ro.ase.semdam_1085; // <-- Pachetul tău

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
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

    // Lista în memorie (în care încărcăm din JSON/CSV înainte de salvare în Room)
    List<Student> listaStudenti = new ArrayList<>();
    TextView tvRezultate;

    // Pune aici URL-ul EXACT din subiectul tău!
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

        // Cerința 2: Titlul activității principale
        setTitle("Proba practică II (Popescu Ion)");

        tvRezultate = findViewById(R.id.tvRezultate);

        // =========================================================================
        // DOAR PENTRU VARIANTA B (4 BUTOANE) - Șterge acest bloc dacă ai MENIU!
        // =========================================================================
        /*
        Button btnIncarcaFisier = findViewById(R.id.btnIncarcaFisier);
        Button btnSalveazaDate = findViewById(R.id.btnSalveazaDate);
        Button btnIncarcaDate = findViewById(R.id.btnIncarcaDate);
        Button btnDespre = findViewById(R.id.btnDespre);

        btnIncarcaFisier.setOnClickListener(v -> actiuneIncarcaFisier());
        btnSalveazaDate.setOnClickListener(v -> actiuneSalveazaDate());
        btnIncarcaDate.setOnClickListener(v -> actiuneIncarcaDate());
        btnDespre.setOnClickListener(v -> actiuneDespre());
        */
    }

    // =========================================================================
    // DOAR PENTRU VARIANTA A (MENIU PRINCIPAL) - Șterge dacă ai 4 BUTOANE!
    // =========================================================================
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

    // =========================================================================
    // CELE 4 ACȚIUNI PRINCIPALE (identice pentru ambele variante!)
    // =========================================================================

    // CERINȚA 4: Încărcare fișier de pe internet -> List<> + Toast
    private void actiuneIncarcaFisier() {
        // Dacă ai JSON, folosești ExtractJSON; dacă ai CSV/TXT, folosești ExtractCSV!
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

    // CERINȚA 5: Salvare în baza de date Room + Toast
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

    // CERINȚA 6: Preluare din Room (Sortare SAU Filtrare) + Afișare în TextView (SAU ListView)
    private void actiuneIncarcaDate() {
        StudentiDB database = StudentiDB.getInstanta(getApplicationContext());

        // --> Alege interogarea potrivită cerinței de la test:
        // VARIANTA 1 (Sortare - Model 1):
        // List<Student> listaDinDB = database.getStudentDao().getAllSortedByMedieDesc();

        // VARIANTA 2 (Filtrare după criteriu - Model 2 / InfoTest2: ex. studenții de la CSIE):
        List<Student> listaDinDB = database.getStudentDao().getByFacultate("CSIE");

        if (listaDinDB.isEmpty()) {
            tvRezultate.setText("Nu există înregistrări care să corespundă criteriului.");
            return;
        }

        // CAZ A: Dacă ai TextView în layout:
        StringBuilder sb = new StringBuilder();
        for (Student st : listaDinDB) {
            sb.append(st.toString()).append("\n\n");
        }
        tvRezultate.setText(sb.toString());

        // CAZ B: Dacă subiectul cere ListView în loc de TextView (ca în InfoTest2.txt):
        // 1. Sus în clasă declari: ListView listView; și în onCreate: listView = findViewById(R.id.listView);
        // 2. Înlocuiești blocul StringBuilder de mai sus cu aceste 3 linii (folosește automat metoda toString()!):
        /*
        ArrayAdapter<Student> adapter = new ArrayAdapter<>(
                getApplicationContext(),
                android.R.layout.simple_list_item_1,
                listaDinDB
        );
        listView.setAdapter(adapter);
        */
    }

    // CERINȚA 7: Deschidere activitate Despre / Statistică
    private void actiuneDespre() {
        Intent intent = new Intent(MainActivity.this, DespreActivity.class);
        startActivity(intent);
    }
}
```

---

### Pasul 4.3 — Codul complet `DespreActivity.java` (Statistică din DB / Despre)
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

## Checklist rapid de erori frecvente (dacă nu merge ceva la test!)

| Simptom | Cauza probabilă | Rezolvare rapidă |
| :--- | :--- | :--- |
| **Nu apare meniul sau titlul sus** | Tema are `.NoActionBar` | În `themes.xml` schimbă părintele în `Theme.MaterialComponents.DayNight.DarkActionBar`. |
| **Aplicația crapă la „Încarcă fișier”** | Lipsește permisiunea de Internet | Adaugă `<uses-permission android:name="android.permission.INTERNET" />` în `AndroidManifest.xml`. |
| **Aplicația se încarcă cu `0` elemente din CSV** | Separator greșit (`,` vs `;`) sau prima linie e header | Deschide linkul în browser și verifică separatorul și dacă prima linie are nume de coloane. |
| **Eroare la compilare în Room (`cannot find getter/constructor`)** | Ai 2 constructori fără `@Ignore` sau lipsește un getter/setter | Pune `@Ignore` pe constructorul gol și generează getteri/setteri pentru **toate** câmpurile (inclusiv `id`). |
| **Room: `Cannot figure out how to save this field` (pentru `Date`)** | Lipsește `@TypeConverters` | Creează `DateConverter.java` și pune `@TypeConverters({DateConverter.class})` pe clasa `RoomDatabase`. |
| **Aplicația crapă imediat la pornire (`NullPointerException` pe `findViewById(R.id.main)`)** | Layout-ul rădăcină nu are `android:id="@+id/main"` | Adaugă `android:id="@+id/main"` pe tag-ul principal din `activity_main.xml` și `activity_despre.xml`. |
