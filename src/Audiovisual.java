import java.io.Serializable;
import java.util.ArrayList;

public abstract class Audiovisual implements Serializable {

    private int id;
    private String title;
    private String genre;
    private double rating;
    private final ArrayList<String> reviews;

    public Audiovisual(String title, String genre, double rating) {
        this.title = title;
        this.genre = genre;
        this.rating = rating;
        this.reviews = new ArrayList<>();
    }

    public Audiovisual(int id, String title, String genre, double rating) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.rating = rating;
        this.reviews = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public double getRating() {
        return rating;
    }

    public ArrayList<String> getReviews() {
        return new ArrayList<>(reviews);
    }

    public void setTitle(String newTitle) {
        this.title = newTitle;
    }

    public void setGenre(String newGenre) {
        this.genre = newGenre;
    }

    public void setRating(double newRating) {
        this.rating = newRating;
    }

    public void addReview(String newReview) {
        reviews.add(newReview);
    }
}