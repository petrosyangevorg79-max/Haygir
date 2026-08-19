package com.haygiir.app.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "authors")
public class Author {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private String nameArmenian;
    private String nameTransliterated;
    private String birthYear;
    private String deathYear;
    private String period;
    private String shortBio;
    private String fullBio;
    private String imageUrl;
    private String mainWorks; // JSON string
    private String famousQuote;
    private String genre;
    private boolean isFavorite;

    public Author(String nameArmenian, String nameTransliterated, String birthYear, String deathYear, 
                  String period, String shortBio, String fullBio, String imageUrl, 
                  String mainWorks, String famousQuote, String genre) {
        this.nameArmenian = nameArmenian;
        this.nameTransliterated = nameTransliterated;
        this.birthYear = birthYear;
        this.deathYear = deathYear;
        this.period = period;
        this.shortBio = shortBio;
        this.fullBio = fullBio;
        this.imageUrl = imageUrl;
        this.mainWorks = mainWorks;
        this.famousQuote = famousQuote;
        this.genre = genre;
        this.isFavorite = false;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNameArmenian() { return nameArmenian; }
    public void setNameArmenian(String nameArmenian) { this.nameArmenian = nameArmenian; }

    public String getNameTransliterated() { return nameTransliterated; }
    public void setNameTransliterated(String nameTransliterated) { this.nameTransliterated = nameTransliterated; }

    public String getBirthYear() { return birthYear; }
    public void setBirthYear(String birthYear) { this.birthYear = birthYear; }

    public String getDeathYear() { return deathYear; }
    public void setDeathYear(String deathYear) { this.deathYear = deathYear; }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }

    public String getShortBio() { return shortBio; }
    public void setShortBio(String shortBio) { this.shortBio = shortBio; }

    public String getFullBio() { return fullBio; }
    public void setFullBio(String fullBio) { this.fullBio = fullBio; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getMainWorks() { return mainWorks; }
    public void setMainWorks(String mainWorks) { this.mainWorks = mainWorks; }

    public String getFamousQuote() { return famousQuote; }
    public void setFamousQuote(String famousQuote) { this.famousQuote = famousQuote; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
}