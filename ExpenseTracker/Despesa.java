package ExpenseTracker;

import java.time.LocalDate;

public class Despesa {
    private int id;
    private String description;
    private double value;
    private LocalDate updatedAt;

    public Despesa(int id, String description, double value, LocalDate updatedAt) {
        this.id = id;
        this.description = description;
        this.value = value;
        this.updatedAt = updatedAt;
    }    

    public void setDescription(String description) {
        this.description = description;
    }

    public void setValue(double value) {
        this.value = value;
    }
    
    public void setUpdatedAt(LocalDate updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public double getValue() {
        return value;
    }

    public LocalDate getUpdatedAt() {
        return updatedAt;
    }
}
