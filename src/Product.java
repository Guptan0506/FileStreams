import java.io.Serializable;

public class Product implements Serializable {
    String name;
    String description;
    String ID;
    double cost;

    private String fixedLength(String value, int len) {
        if (value == null) value = "";
        if (value.length() > len) return value.substring(0, len); // trim
        return String.format("%-" + len + "s", value); // right-pad with spaces
    }

    public Product(String name, String description, String ID) {
        this.name = name;
        this.description = description;
        this.ID = ID;
        this.cost = 0.0;
    }

    public String getName() {
        return name;
    }

    public String setName() {
        this.name = fixedLength(name, 35);
        return this.name;
    }

    public String getDescription() {
        return description;
    }

    public String setDescription() {
        this.description = fixedLength(description, 75);
        return this.description;
    }

    public String getID() {
        return ID;
    }

    public String setID() {
        this.ID = fixedLength(ID, 6);
        return this.ID;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    @Override
    public String toString() {
        return "Product{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", ID='" + ID + '\'' +
                ", cost=" + cost +
                '}';
    }

    public String toCSVDataString() {
        return ID + ", " + name + ", " + description + ", " + cost;
    }

    public String toXMLDataString() {
        return "<Product>\n" +
                "   <ID>" + ID + "</ID>\n" +
                "   <Name>" + name + "</Name>\n" +
                "   <Description>" + description + "</Description>\n" +
                "   <Cost>" + cost + "</Cost>\n" +
                "</Product>";
    }

    public String toJSONDataString() {
        return "{ \"ID\": \"" + ID +
                "\", \"name\": \"" + name +
                "\", \"description\": \"" + description +
                "\", \"cost\": " +
                cost + " }";
    }

    public String getId() {
        return ID;
    }
}
