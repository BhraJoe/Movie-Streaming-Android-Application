package com.streamio.movieapp.models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "movies")
public class Movie implements Parcelable {
    @PrimaryKey
    @NonNull
    public String id;

    public String title;
    public String overview;
    public String posterPath;
    public String backdropPath;
    public String trailerUrl;
    public int releaseYear;
    public int durationMinutes;
    public String genre;
    public String language;
    public String country;
    public String cast;
    public String director;
    public String ageRating;
    public double rating;
    public boolean isPremium;
    public String hlsPlaybackUrl;
    public String createdAt;

    public Movie() {
    }

    protected Movie(Parcel in) {
        id = in.readString();
        title = in.readString();
        overview = in.readString();
        posterPath = in.readString();
        backdropPath = in.readString();
        trailerUrl = in.readString();
        releaseYear = in.readInt();
        durationMinutes = in.readInt();
        genre = in.readString();
        language = in.readString();
        country = in.readString();
        cast = in.readString();
        director = in.readString();
        ageRating = in.readString();
        rating = in.readDouble();
        isPremium = in.readByte() != 0;
        hlsPlaybackUrl = in.readString();
        createdAt = in.readString();
    }

    public static final Creator<Movie> CREATOR = new Creator<Movie>() {
        @Override
        public Movie createFromParcel(Parcel in) {
            return new Movie(in);
        }

        @Override
        public Movie[] newArray(int size) {
            return new Movie[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(title);
        dest.writeString(overview);
        dest.writeString(posterPath);
        dest.writeString(backdropPath);
        dest.writeString(trailerUrl);
        dest.writeInt(releaseYear);
        dest.writeInt(durationMinutes);
        dest.writeString(genre);
        dest.writeString(language);
        dest.writeString(country);
        dest.writeString(cast);
        dest.writeString(director);
        dest.writeString(ageRating);
        dest.writeDouble(rating);
        dest.writeByte((byte) (isPremium ? 1 : 0));
        dest.writeString(hlsPlaybackUrl);
        dest.writeString(createdAt);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getOverview() {
        return overview;
    }

    public void setOverview(String overview) {
        this.overview = overview;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public void setPosterPath(String posterPath) {
        this.posterPath = posterPath;
    }

    public String getBackdropPath() {
        return backdropPath;
    }

    public void setBackdropPath(String backdropPath) {
        this.backdropPath = backdropPath;
    }

    public String getTrailerUrl() {
        return trailerUrl;
    }

    public void setTrailerUrl(String trailerUrl) {
        this.trailerUrl = trailerUrl;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(int releaseYear) {
        this.releaseYear = releaseYear;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCast() {
        return cast;
    }

    public void setCast(String cast) {
        this.cast = cast;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public String getAgeRating() {
        return ageRating;
    }

    public void setAgeRating(String ageRating) {
        this.ageRating = ageRating;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public boolean isPremium() {
        return isPremium;
    }

    public void setPremium(boolean premium) {
        isPremium = premium;
    }

    public String getHlsPlaybackUrl() {
        return hlsPlaybackUrl;
    }

    public void setHlsPlaybackUrl(String hlsPlaybackUrl) {
        this.hlsPlaybackUrl = hlsPlaybackUrl;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
