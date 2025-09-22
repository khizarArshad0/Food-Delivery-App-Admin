package x21l_5388_com.example.pezziousadmin;

public class Product {
    private String id;
    private String name;
    private  String type;
    private String description;
    private double price;
    private String imageBase64;

    public Product() {
        // Required no-argument constructor
    }

    // Constructor with id, name, description, etc.
    public Product(String id, String name, String description, double price, String imageBase64) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageBase64 = imageBase64;
    }

    // Getters and setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public  String getType()
    {
        return  type;
    }
    public void setType(String type){
        this.type=type;
    }
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getImageBase64() {
        return imageBase64;
    }

    public void setImageBase64(String imageBase64) {
        this.imageBase64 = imageBase64;
    }
}
