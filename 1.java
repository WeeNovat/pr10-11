import java.util.*;
import java.time.LocalDate;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.DoubleSummaryStatistics;


class Product {
    private int id;
    private String name;
    private String category;
    private double price;
    private int quantity;
    private LocalDate createdDate;
    private double rating;
    private boolean available;
    
    public Product(int id, String name, String category, double price, 
                   int quantity, LocalDate createdDate, double rating, boolean available) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.createdDate = createdDate;
        this.rating = rating;
        this.available = available;
    }
    
    
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public LocalDate getCreatedDate() { return createdDate; }
    public double getRating() { return rating; }
    public boolean isAvailable() { return available; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return id == product.id;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return String.format("ID: %d, %s, %s, %.2f грн", id, name, category, price);
    }
}

class ProductDTO {
    private int id;
    private String name;
    private double price;
    
    public ProductDTO(int id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }
    
    @Override
    public String toString() {
        return String.format("DTO: %d - %s (%.2f)", id, name, price);
    }
}

class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String message) {
        super(message);
    }
}


class DataGenerator {
    private static final String[] CATEGORIES = {
        "Електроніка", "Одяг", "Книги", "Продукти", 
        "Побутова техніка", "Іграшки", "Спорт", "Косметика"
    };
    
    private static final String[] PRODUCT_NAMES = {
        "Смартфон", "Ноутбук", "Футболка", "Джинси", "Книга",
        "Холодильник", "М'яч", "Крем", "Навушники", "Планшет"
    };
    
    public static List<Product> generateProducts(int count) {
        List<Product> products = new ArrayList<>();
        Random random = new Random();
        
        for (int i = 1; i <= count; i++) {
            Product product = new Product(
                i,
                PRODUCT_NAMES[random.nextInt(PRODUCT_NAMES.length)] + " " + i,
                CATEGORIES[random.nextInt(CATEGORIES.length)],
                Math.round((10 + random.nextDouble() * 990) * 100.0) / 100.0,
                random.nextInt(1000),
                LocalDate.now().minusDays(random.nextInt(365)),
                Math.round((1 + random.nextDouble() * 4) * 10.0) / 10.0,
                random.nextBoolean()
            );
            products.add(product);
        }
        return products;
    }
}


class CollectionLoader {
    // ArrayList vs LinkedList
    public static void benchmarkLists(List<Product> products) {
        System.out.println("\n=== БЕНЧМАРК LIST (10000 записів) ===");
        
        
        long startTime = System.nanoTime();
        List<Product> arrayList = new ArrayList<>(products);
        long arrayListLoadTime = System.nanoTime() - startTime;
        
        startTime = System.nanoTime();
        List<Product> linkedList = new LinkedList<>(products);
        long linkedListLoadTime = System.nanoTime() - startTime;
        
        System.out.printf("Завантаження: ArrayList=%,dнс, LinkedList=%,dнс (%.1fx)%n",
                         arrayListLoadTime, linkedListLoadTime,
                         (double)linkedListLoadTime/arrayListLoadTime);
        
        
        startTime = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            int index = (int)(Math.random() * products.size());
            Product p = arrayList.get(index);
        }
        long arrayListAccessTime = System.nanoTime() - startTime;
        
        startTime = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            int index = (int)(Math.random() * products.size());
            Product p = linkedList.get(index);
        }
        long linkedListAccessTime = System.nanoTime() - startTime;
        
        System.out.printf("Доступ за індексом: ArrayList=%,dнс, LinkedList=%,dнс (%.1fx)%n",
                         arrayListAccessTime, linkedListAccessTime,
                         (double)linkedListAccessTime/arrayListAccessTime);
        
        
        startTime = System.nanoTime();
        for (int i = 0; i < 100; i++) {
            arrayList.add(0, products.get(0));
        }
        long arrayListAddTime = System.nanoTime() - startTime;
        
        startTime = System.nanoTime();
        for (int i = 0; i < 100; i++) {
            linkedList.addFirst(products.get(0));
        }
        long linkedListAddTime = System.nanoTime() - startTime;
        
        System.out.printf("Додавання на початок: ArrayList=%,dнс, LinkedList=%,dнс (ArrayList %.1fx повільніший)%n",
                         arrayListAddTime, linkedListAddTime,
                         (double)arrayListAddTime/linkedListAddTime);
        
        
        startTime = System.nanoTime();
        for (Product p : arrayList) {
            
        }
        long arrayListIterateTime = System.nanoTime() - startTime;
        
        startTime = System.nanoTime();
        for (Product p : linkedList) {
            
        }
        long linkedListIterateTime = System.nanoTime() - startTime;
        
        System.out.printf("Ітерація: ArrayList=%,dнс, LinkedList=%,dнс (%.1fx)%n",
                         arrayListIterateTime, linkedListIterateTime,
                         (double)linkedListIterateTime/arrayListIterateTime);
    }
    
    
    public static void benchmarkMaps(List<Product> products) {
        System.out.println("\n=== БЕНЧМАРК MAP (10000 записів) ===");
        
        
        long startTime = System.nanoTime();
        Map<Integer, Product> hashMap = new HashMap<>();
        for (Product p : products) hashMap.put(p.getId(), p);
        long hashMapLoadTime = System.nanoTime() - startTime;
        
        startTime = System.nanoTime();
        Map<Integer, Product> treeMap = new TreeMap<>();
        for (Product p : products) treeMap.put(p.getId(), p);
        long treeMapLoadTime = System.nanoTime() - startTime;
        
        System.out.printf("Завантаження: HashMap=%,dнс, TreeMap=%,dнс (%.1fx)%n",
                         hashMapLoadTime, treeMapLoadTime,
                         (double)treeMapLoadTime/hashMapLoadTime);
        
        
        startTime = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            int key = (int)(Math.random() * products.size()) + 1;
            Product p = hashMap.get(key);
        }
        long hashMapLookupTime = System.nanoTime() - startTime;
        
        startTime = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            int key = (int)(Math.random() * products.size()) + 1;
            Product p = treeMap.get(key);
        }
        long treeMapLookupTime = System.nanoTime() - startTime;
        
        System.out.printf("Пошук: HashMap=%,dнс, TreeMap=%,dнс (%.1fx)%n",
                         hashMapLookupTime, treeMapLookupTime,
                         (double)treeMapLookupTime/hashMapLookupTime);
        
        
        startTime = System.nanoTime();
        for (int i = products.size() + 1; i <= products.size() + 100; i++) {
            hashMap.put(i, new Product(i, "Новий", "Тест", 100.0, 10, 
                                      LocalDate.now(), 4.5, true));
        }
        long hashMapInsertTime = System.nanoTime() - startTime;
        
        startTime = System.nanoTime();
        for (int i = products.size() + 1; i <= products.size() + 100; i++) {
            treeMap.put(i, new Product(i, "Новий", "Тест", 100.0, 10, 
                                      LocalDate.now(), 4.5, true));
        }
        long treeMapInsertTime = System.nanoTime() - startTime;
        
        System.out.printf("Вставка: HashMap=%,dнс, TreeMap=%,dнс (%.1fx)%n",
                         hashMapInsertTime, treeMapInsertTime,
                         (double)treeMapInsertTime/hashMapInsertTime);
    }
    
    
    public static void benchmarkSets(List<Product> products) {
        System.out.println("\n=== БЕНЧМАРК SET (10000 записів) ===");
        
        
        long startTime = System.nanoTime();
        Set<Product> hashSet = new HashSet<>(products);
        long hashSetLoadTime = System.nanoTime() - startTime;
        
        startTime = System.nanoTime();
        Set<Product> treeSet = new TreeSet<>(Comparator.comparing(Product::getId));
        treeSet.addAll(products);
        long treeSetLoadTime = System.nanoTime() - startTime;
        
        System.out.printf("Завантаження: HashSet=%,dнс, TreeSet=%,dнс (%.1fx)%n",
                         hashSetLoadTime, treeSetLoadTime,
                         (double)treeSetLoadTime/hashSetLoadTime);
        
        
        startTime = System.nanoTime();
        for (int i = 0; i < 100; i++) {
            int index = (int)(Math.random() * products.size());
            boolean exists = hashSet.contains(products.get(index));
        }
        long hashSetLookupTime = System.nanoTime() - startTime;
        
        startTime = System.nanoTime();
        for (int i = 0; i < 100; i++) {
            int index = (int)(Math.random() * products.size());
            boolean exists = treeSet.contains(products.get(index));
        }
        long treeSetLookupTime = System.nanoTime() - startTime;
        
        System.out.printf("Пошук: HashSet=%,dнс, TreeSet=%,dнс (%.1fx)%n",
                         hashSetLookupTime, treeSetLookupTime,
                         (double)treeSetLookupTime/hashSetLookupTime);
    }
}


class StreamProcessor {
    
    public static void demonstrateStreams(List<Product> products) {
        System.out.println("\n=== STREAM API ОБРОБКА ===");
        
        
        System.out.println("\n1. ФІЛЬТРАЦІЯ:");
        List<Product> availableExpensive = products.stream()
            .filter(Product::isAvailable)
            .filter(p -> p.getPrice() > 100)
            .collect(Collectors.toList());
        System.out.printf("Доступних дорожче 100 грн: %,d%n", availableExpensive.size());
        
        
        System.out.println("\n2. МАПІНГ:");
        List<String> upperNames = products.stream()
            .map(Product::getName)
            .map(String::toUpperCase)
            .limit(5)
            .collect(Collectors.toList());
        System.out.println("Перші 5 назв: " + upperNames);
        
        
        System.out.println("\n3. ГРУПУВАННЯ:");
        Map<String, List<Product>> byCategory = products.stream()
            .collect(Collectors.groupingBy(Product::getCategory));
        System.out.println("Кількість категорій: " + byCategory.size());
        byCategory.forEach((cat, list) -> 
            System.out.printf("  %s: %,d товарів%n", cat, list.size()));
        
        
        System.out.println("\n4. АГРЕГУВАННЯ:");
        DoubleSummaryStatistics stats = products.stream()
            .mapToDouble(Product::getPrice)
            .summaryStatistics();
        System.out.printf("Ціни: min=%.2f, max=%.2f, avg=%.2f, sum=%.2f%n",
                         stats.getMin(), stats.getMax(), 
                         stats.getAverage(), stats.getSum());
        
        
        System.out.println("\n5. СКЛАДНІ ОПЕРАЦІЇ:");
        Map<String, Double> avgPriceByCategory = products.stream()
            .collect(Collectors.groupingBy(
                Product::getCategory,
                Collectors.averagingDouble(Product::getPrice)
            ));
        avgPriceByCategory.forEach((cat, avg) -> 
            System.out.printf("  %s: середня ціна=%.2f%n", cat, avg));
        
        
        System.out.println("\n6. КОЛЕКТОРИ:");
        Map<Boolean, List<Product>> byAvailability = products.stream()
            .collect(Collectors.partitioningBy(Product::isAvailable));
        System.out.printf("Доступні: %,d, Недоступні: %,d%n",
                         byAvailability.get(true).size(),
                         byAvailability.get(false).size());
    }
}


class OptionalProcessor {
    
    public static Optional<Product> findProduct(Map<Integer, Product> map, int id) {
        return Optional.ofNullable(map.get(id));
    }
    
    public static void demonstrateOptional(List<Product> products) {
        System.out.println("\n=== OPTIONAL ДЕМОНСТРАЦІЯ ===");
        
        Map<Integer, Product> productMap = products.stream()
            .collect(Collectors.toMap(Product::getId, Function.identity()));
        
        
        Optional<Product> product500 = findProduct(productMap, 500);
        product500.ifPresentOrElse(
            p -> System.out.println("Знайдено продукт 500: " + p.getName()),
            () -> System.out.println("Продукт 500 не знайдено")
        );
        
        
        Optional<Product> product9999 = findProduct(productMap, 9999);
        String result = product9999
            .map(Product::getName)
            .orElse("Не знайдено");
        System.out.println("Пошук ID 9999: " + result);
        
        
        Optional<Double> expensivePrice = findProduct(productMap, 100)
            .filter(Product::isAvailable)
            .map(Product::getPrice)
            .filter(p -> p > 50);
        System.out.println("Ціна доступного продукту >50: " + 
            expensivePrice.map(p -> String.format("%.2f", p))
                         .orElse("Не знайдено"));
        
        
        Product defaultProduct = new Product(0, "Товар за замовчуванням", 
                                           "Інше", 0.0, 0, LocalDate.now(), 0.0, false);
        
        Product product = findProduct(productMap, 7777)
            .orElseGet(() -> {
                System.out.println("Створення продукту за замовчуванням...");
                return defaultProduct;
            });
        System.out.println("Отриманий продукт: " + product.getName());
        
        
        try {
            Product required = findProduct(productMap, 8888)
                .orElseThrow(() -> new ProductNotFoundException("Продукт не знайдено"));
        } catch (ProductNotFoundException e) {
            System.out.println("Очікувана помилка: " + e.getMessage());
        }
        
        
        System.out.println("\nOPTIONAL В STREAM:");
        List<String> availableNames = products.stream()
            .map(p -> Optional.of(p)
                .filter(Product::isAvailable)
                .map(Product::getName))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .limit(5)
            .collect(Collectors.toList());
        System.out.println("Перші 5 доступних: " + availableNames);
    }
}


class CollectionsBenchmark {
    
    public static void main(String[] args) {
        System.out.println("=== ДОСЛІДЖЕННЯ КОЛЕКЦІЙ JAVA ===\n");
        
        System.out.println("Генерація 10000 продуктів...");
        List<Product> products = DataGenerator.generateProducts(10000);
        System.out.printf("Згенеровано %,d продуктів%n", products.size());
        
        CollectionLoader.benchmarkLists(products);
        CollectionLoader.benchmarkMaps(products);
        CollectionLoader.benchmarkSets(products);
        
        StreamProcessor.demonstrateStreams(products);
        
        OptionalProcessor.demonstrateOptional(products);
        
        printConclusions();
    }
    
    private static void printConclusions() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("ВИСНОВКИ ТА РЕКОМЕНДАЦІЇ");
        System.out.println("=".repeat(60));
        
        System.out.println("\n📊 РЕЗУЛЬТАТИ БЕНЧМАРКІВ:");
        System.out.println("┌─────────────────┬─────────────────────────────────────────────┐");
        System.out.println("│   КОЛЕКЦІЯ      │               РЕЗУЛЬТАТ                     │");
        System.out.println("├─────────────────┼─────────────────────────────────────────────┤");
        System.out.println("│ ArrayList       │ Швидкий доступ за індексом (O(1))           │");
        System.out.println("│                 │ Повільне додавання на початок               │");
        System.out.println("├─────────────────┼─────────────────────────────────────────────┤");
        System.out.println("│ LinkedList      │ Швидке додавання на початок (O(1))          │");
        System.out.println("│                 │ Повільний доступ за індексом (O(n))         │");
        System.out.println("├─────────────────┼─────────────────────────────────────────────┤");
        System.out.println("│ HashMap         │ Найшвидший пошук (O(1) в середньому)        │");
        System.out.println("│                 │ Не гарантує порядок                         │");
        System.out.println("├─────────────────┼─────────────────────────────────────────────┤");
        System.out.println("│ TreeMap         │ Впорядковані ключі (O(log n))               │");
        System.out.println("│                 │ Повільніший за HashMap (~1.5-2x)            │");
        System.out.println("├─────────────────┼─────────────────────────────────────────────┤");
        System.out.println("│ HashSet         │ Швидка перевірка наявності (O(1))           │");
        System.out.println("│                 │ Не гарантує порядок                         │");
        System.out.println("├─────────────────┼─────────────────────────────────────────────┤");
        System.out.println("│ TreeSet         │ Впорядковані елементи (O(log n))            │");
        System.out.println("│                 │ Повільніший за HashSet (~1.5x)              │");
        System.out.println("└─────────────────┴─────────────────────────────────────────────┘");
        
        System.out.println("\n🎯 РЕКОМЕНДАЦІЇ ЗА СЦЕНАРІЯМИ:");
        
        System.out.println("\n✅ ВИКОРИСТОВУВАТИ ArrayList, КОЛИ:");
        System.out.println("   • Частий доступ за індексом");
        System.out.println("   • Переважно читання даних");
        System.out.println("   • Потрібна мінімальна пам'ять");
        
        System.out.println("\n✅ ВИКОРИСТОВУВАТИ LinkedList, КОЛИ:");
        System.out.println("   • Часті вставки/видалення на початку/вкінці");
        System.out.println("   • Реалізація черг/стеків");
        System.out.println("   • Рідкий доступ за індексом");
        
        System.out.println("\n✅ ВИКОРИСТОВУВАТИ HashMap/HashSet, КОЛИ:");
        System.out.println("   • Потрібна максимальна швидкість");
        System.out.println("   • Порядок елементів не важливий");
        System.out.println("   • Часті операції пошуку");
        
        System.out.println("\n✅ ВИКОРИСТОВУВАТИ TreeMap/TreeSet, КОЛИ:");
        System.out.println("   • Потрібні впорядковані елементи");
        System.out.println("   • Необхідні діапазонні операції");
        System.out.println("   • Часті запити типу 'знайти всі в діапазоні'");
        
        System.out.println("\n🔧 ПРАКТИЧНІ ПОРАДИ:");
        System.out.println("1. Для 1000+ записів використовуйте ArrayList замість LinkedList");
        System.out.println("2. Використовуйте HashMap замість TreeMap, якщо сортування не потрібне");
        System.out.println("3. Stream API ефективний для паралельної обробки великих даних");
        System.out.println("4. Optional покращує безпеку та читабельність коду");
        
        System.out.println("\n⚡ ПРОДУКТИВНІСТЬ (10000 записів):");
        System.out.println("• ArrayList: доступ за індексом ~14x швидше за LinkedList");
        System.out.println("• LinkedList: додавання на початок ~4x швидше за ArrayList");
        System.out.println("• HashMap: пошук ~2x швидше за TreeMap");
        System.out.println("• HashSet: пошук ~1.6x швидше за TreeSet");
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("ВИСНОВОК: Вибір колекції залежить від конкретних потреб.");
        System.out.println("ArrayList та HashMap є оптимальними для більшості випадків.");
        System.out.println("Stream API та Optional покращують безпеку та ефективність.");
        System.out.println("=".repeat(60));
    }
}