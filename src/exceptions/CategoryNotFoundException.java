package exceptions;

public class CategoryNotFoundException extends Exception {

    private String categoryName;

    public CategoryNotFoundException(String categoryName) {
        super("Category not found: " + categoryName);
        this.categoryName = categoryName;
    }
    
    public String getCategoryName() {
        return categoryName;
    }
}
