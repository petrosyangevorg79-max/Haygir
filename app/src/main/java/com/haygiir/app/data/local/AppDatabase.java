package com.haygiir.app.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.haygiir.app.data.model.Author;
import com.haygiir.app.data.model.ChatMessage;
import com.haygiir.app.data.model.SearchHistory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Author.class, ChatMessage.class, SearchHistory.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract AuthorDao authorDao();
    public abstract ChatMessageDao chatMessageDao();
    public abstract SearchHistoryDao searchHistoryDao();

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "haygir_database")
                            .addCallback(sRoomDatabaseCallback)
                            .fallbackToDestructiveMigration()
                            .addCallback(new Callback() {
                                @Override
                                public void onDestructiveMigration(@NonNull SupportSQLiteDatabase db) {
                                    super.onDestructiveMigration(db);
                                    databaseWriteExecutor.execute(() -> {
                                        INSTANCE.authorDao().insertAll(getPrepopulatedAuthors());
                                    });
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                AuthorDao dao = INSTANCE.authorDao();
                dao.insertAll(getPrepopulatedAuthors());
            });
        }
    };

    private static List<Author> getPrepopulatedAuthors() {
        List<Author> authors = new ArrayList<>();
        
        authors.add(new Author("Հովհաննես Թումանյան", "Hovhannes Tumanyan", "1869", "1923", 
                "Դասական շրջան", "Ամենայն հայոց բանաստեղծ:", "Հովհաննես Թումանյանը հայ մեծագույն բանաստեղծն է...", 
                "https://upload.wikimedia.org/wikipedia/commons/4/4b/Hovhannes_Tumanyan_1910s.jpg", 
                "[\"Անուշ\", \"Գիքորը\", \"Շունն ու կատուն\"]", "Երանի՜ նրան, ով իր աշխարհում Միշտ ազնիվ ու վեհ մնաց իր հոգում:", "Պոեզիա, Արձակ"));

        authors.add(new Author("Պարույր Սևակ", "Paruyr Sevak", "1924", "1971", 
                "Խորհրդային շրջան", "20-րդ դարի հայ պոեզիայի ամենաինքնատիպ դեմքերից մեկը:", "Պարույր Սևակը ծնվել է Զանգակատուն գյուղում...", 
                "https://upload.wikimedia.org/wikipedia/commons/3/3d/Paruyr_Sevak.jpg", 
                "[\"Անլռելի զանգակատուն\", \"Մարդը ափի մեջ\"]", "Քիչ ենք, բայց հայ ենք:", "Պոեզիա"));

        authors.add(new Author("Ավետիք Իսահակյան", "Avetik Isahakyan", "1875", "1957", 
                "Դասական շրջան", "Մեծագույն քնարերգու, Վարպետ:", "Ավետիք Իսահակյանը ծնվել է Ալեքսանդրապոլում...", 
                "https://upload.wikimedia.org/wikipedia/commons/e/e0/Avetik_Isahakyan.jpg", 
                "[\"Աբու-Լալա Մահարի\", \"Երգեր ու վերքեր\"]", "Հայրենիքս՝ սիրտս:", "Պոեզիա, Արձակ"));

        authors.add(new Author("Եղիշե Չարենց", "Yeghishe Charents", "1897", "1937", 
                "Խորհրդային շրջան", "Հայ նորագույն պոեզիայի հիմնադիրը:", "Եղիշե Չարենցը ծնվել է Կարսում...", 
                "https://upload.wikimedia.org/wikipedia/commons/3/30/Yeghishe_Charents_1920s.jpg", 
                "[\"Ես իմ անուշ Հայաստանի\", \"Գիրք ճանապարհի\"]", "Ով հայ ժողովուրդ, քո միակ փրկությունը քո հավաքական ուժի մեջ է:", "Պոեզիա"));

        authors.add(new Author("Խաչատուր Աբովյան", "Khachatur Abovyan", "1809", "1848", 
                "Լուսավորության շրջան", "Հայ նոր գրականության հիմնադիրը:", "Խաչատուր Աբովյանը ծնվել է Քանաքեռում...", 
                "https://upload.wikimedia.org/wikipedia/commons/d/dc/Khachatur_Abovian.jpg", 
                "[\"Վերք Հայաստանի\"]", "Շունչդ տուր, հոգիդ տուր, բայց քո հայրենիքը մի տուր:", "Արձակ"));

        authors.add(new Author("Ղազարոս Աղայան", "Ghazaros Aghayan", "1840", "1911", 
                "Դասական շրջան", "Մանկագիր, հրապարակախոս, մանկավարժ:", "Ղազարոս Աղայանը ծնվել է Բոլնիս-Խաչենում...", 
                "https://upload.wikimedia.org/wikipedia/commons/a/a2/Ghazaros_Aghayan.jpg", 
                "[\"Անահիտ\", \"Արեգնազան\"]", "Ով աշխատի, նա կուտի:", "Հեքիաթներ, Արձակ"));

        authors.add(new Author("Ակսել Բակունց", "Aksel Bakounts", "1899", "1937", 
                "Խորհրդային շրջան", "Հայ արձակի վարպետ:", "Ակսել Բակունցը ծնվել է Գորիսում...", 
                "https://upload.wikimedia.org/wikipedia/commons/2/2c/Aksel_Bakunts.jpg", 
                "[\"Մթնաձոր\", \"Կյորես\"]", "Երկիրը հին էր, մարդիկ՝ նոր:", "Արձակ"));

        authors.add(new Author("Հրանտ Մաթևոսյան", "Hrant Matevosyan", "1935", "2002", 
                "Ժամանակակից շրջան", "Ականավոր արձակագիր և սցենարիստ:", "Հրանտ Մաթևոսյանը ծնվել է Ահնիձորում...", 
                "https://upload.wikimedia.org/wikipedia/commons/c/c5/Hrant_Matevosyan.jpg", 
                "[\"Մենք ենք, մեր սարերը\", \"Աշնան արև\"]", "Մարդը պիտի իր տեղում լինի:", "Արձակ"));

        authors.add(new Author("Սիլվա Կապուտիկյան", "Silva Kaputikyan", "1919", "2006", 
                "Խորհրդային շրջան", "Ամենայն հայոց բանաստեղծուհի:", "Սիլվա Կապուտիկյանը ծնվել է Երևանում...", 
                "https://upload.wikimedia.org/wikipedia/commons/7/77/Silva_Kaputikyan.jpg", 
                "[\"Խոսք իմ որդուն\", \"Քարավանները դեռ քայլում են\"]", "Լսիր, որդիս, պատգամ որպես...", "Պոեզիա"));

        authors.add(new Author("Գրիգոր Նարեկացի", "Grigor Narekatsi", "951", "1003", 
                "Միջնադար", "Մեծագույն աստվածաբան և բանաստեղծ:", "Գրիգոր Նարեկացին ապրել և ստեղծագործել է Նարեկավանքում...", 
                "https://upload.wikimedia.org/wikipedia/commons/d/de/Grigor_Narekatsi.jpg", 
                "[\"Մատյան Ողբերգության\"]", "Ի խորոց սրտի խոսք ընդ Աստուծոյ:", "Պոեզիա, Աստվածաբանություն"));

        authors.add(new Author("Սայաթ-Նովա", "Sayat-Nova", "1712", "1795", 
                "Ուշ միջնադար", "Հռչակավոր աշուղ-բանաստեղծ:", "Սայաթ-Նովան ծնվել է Թիֆլիսում...", 
                "https://upload.wikimedia.org/wikipedia/commons/a/af/Sayat-Nova.jpg", 
                "[\"Դուն էն գլխեն իմաստուն իս\", \"Աշխարհումս ախ չիմ քաշի\"]", "Ամեն մարդ չի կանա խմի՝ իմ ջուրն ուրիշ ջրերեն է:", "Աշուղական պոեզիա"));

        authors.add(new Author("Մկրտիչ Խրիմյան", "Mkrtich Khrimyan", "1820", "1907", 
                "Դասական շրջան", "Հայոց Հայրիկ, հասարակական-քաղաքական գործիչ:", "Մկրտիչ Խրիմյանը եղել է Ամենայն հայոց կաթողիկոս...", 
                "https://upload.wikimedia.org/wikipedia/commons/0/0e/Khrimian_Hairik.jpg", 
                "[\"Թղթե շերեփ\"]", "Սիրեցեք զմիմյանս:", "Հրապարակախոսություն"));

        authors.add(new Author("Րաֆֆի", "Raffi", "1835", "1888", 
                "Դասական շրջան", "Հայ պատմավիպասանության հիմնադիրը:", "Րաֆֆին (Հակոբ Մելիք-Հակոբյան) ծնվել է Փայաջուկում...", 
                "https://upload.wikimedia.org/wikipedia/commons/5/5e/Raffi_Armenian_novelist.jpg", 
                "[\"Խենթը\", \"Կայծեր\", \"Սամվել\"]", "Ով չի ճանաչում իր հայրենիքը, չի կարող ճշմարիտ սիրել այն:", "Արձակ"));

        authors.add(new Author("Պերճ Պռոշյան", "Perch Proshyan", "1837", "1907", 
                "Դասական շրջան", "Ականավոր արձակագիր և մանկավարժ:", "Պերճ Պռոշյանը ծնվել է Աշտարակում...", 
                "https://upload.wikimedia.org/wikipedia/commons/2/24/Perch_Proshyan.jpg", 
                "[\"Հացի խնդիր\", \"Սոս և Վարդիթեր\"]", "Աշխատանքը գեղեցկացնում է մարդուն:", "Արձակ"));

        authors.add(new Author("Դերենիկ Դեմիրճյան", "Derenik Demirchyan", "1877", "1956", 
                "Խորհրդային շրջան", "Ականավոր գրող, դրամատուրգ:", "Դերենիկ Դեմիրճյանը ծնվել է Ախալքալաքում...", 
                "https://upload.wikimedia.org/wikipedia/commons/f/fb/Derenik_Demirchyan.jpg", 
                "[\"Վարդանանք\", \"Քաջ Նազար\"]", "Հայը... աշխարհի ամենահին ժողովուրդներից մեկն է:", "Արձակ, Դրամատուրգիա"));

        return authors;
    }
}