import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;


@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@interface IntRange {
    int min() default 0;
    int max() default Integer.MAX_VALUE;
    String message() default "Значення виходить за межі діапазону";
}


@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@interface TextValidation {
    boolean notNull() default true;
    String regex() default ".*"; 
    String message() default "Помилка формату тексту або пусте значення";
}


class User {
    
    @TextValidation(regex = "^[A-Z][a-zA-Z]*$", message = "Ім'я має починатися з великої літери")
    private String name;

    
    @IntRange(min = 18, max = 100, message = "Вік має бути від 18 до 100")
    private int age;

    @TextValidation(regex = "^.+@.+$", message = "Невірний формат Email")
    private String email;

    public User(String name, int age, String email) {
        this.name = name;
        this.age = age;
        this.email = email;
    }
}

class Product {

    @TextValidation(notNull = true, message = "Назва товару не може бути порожньою")
    private String title;

 
    @TextValidation(regex = "\\d{6}", message = "Артикул має містити рівно 6 цифр")
    private String sku;

  
    @IntRange(min = 1, message = "Ціна має бути більше 0")
    private int price;

    public Product(String title, String sku, int price) {
        this.title = title;
        this.sku = sku;
        this.price = price;
    }
}



class Validator {
 
 
    public static List<String> validate(Object object) {
        List<String> errors = new ArrayList<>();
        Class<?> clazz = object.getClass();

       
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);

            try {
                Object value = field.get(object);
                String fieldName = field.getName();

                
                if (field.isAnnotationPresent(IntRange.class)) {
                    IntRange annotation = field.getAnnotation(IntRange.class);
                    if (value instanceof Integer) { 
                        int intValue = (int) value;
                        if (intValue < annotation.min() || intValue > annotation.max()) {
                            errors.add(String.format("Поле '%s': %s (Поточне: %d, Ліміт: [%d-%d])",
                                    fieldName, annotation.message(), intValue, annotation.min(), annotation.max()));
                        }
                    }
                }

            
                if (field.isAnnotationPresent(TextValidation.class)) {
                    TextValidation annotation = field.getAnnotation(TextValidation.class);
                    
                   
                    if (annotation.notNull() && value == null) {
                        errors.add(String.format("Поле '%s': Значення є null, але поле обов'язкове", fieldName));
                    } 
                    
                   
                    if (value instanceof String) {
                        String strValue = (String) value;
                        if (!Pattern.matches(annotation.regex(), strValue)) {
                            errors.add(String.format("Поле '%s': %s (Значення: \"%s\")",
                                    fieldName, annotation.message(), strValue));
                        }
                    }
                }

            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        return errors;
    }
}


 class UnifiedValidationDemo {
    public static void main(String[] args) {
        System.out.println("=== ПОЧАТОК ЗВІТУ ВАЛІДАЦІЇ ===\n");


        User invalidUser = new User("ivan", 15, "ivan.com");
        

        Product invalidProduct = new Product("Ноутбук", "123", 0);

        Product validProduct = new Product("Смартфон", "123456", 12000);


        checkAndReport(invalidUser, "Invalid User (Ivan)");
        checkAndReport(invalidProduct, "Invalid Product (Laptop)");
        checkAndReport(validProduct, "Valid Product (Smartphone)");
        
        System.out.println("\n=== КІНЕЦЬ ЗВІТУ ===");
        printConclusions();
    }

    private static void checkAndReport(Object obj, String objName) {
        System.out.println(">>> Перевірка об'єкта: " + objName);
        List<String> violations = Validator.validate(obj);

        if (violations.isEmpty()) {
            System.out.println(" УСПІХ: Порушень не виявлено.");
        } else {
            System.out.println("ПОМИЛКА: Знайдено порушення:");
            for (String error : violations) {
                System.out.println("   - " + error);
            }
        }
        System.out.println("--------------------------------------------------");
    }

    private static void printConclusions() {
        System.out.println("\nВисновки:");
        System.out.println("1. Анотації дозволяють відокремити правила валідації від бізнес-логіки.");
        System.out.println("2. Java Reflection API дозволяє динамічно зчитувати ці правила під час виконання.");
        System.out.println("3. Такий підхід робить код чистішим і зменшує дублювання перевірок (if-else).");
    }
}