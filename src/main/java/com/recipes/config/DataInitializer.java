package com.recipes.config;

import com.recipes.entity.*;
import com.recipes.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final CuisineRepository cuisineRepository;
    private final IngredientRepository ingredientRepository;
    private final UnitRepository unitRepository;
    private final TagRepository tagRepository;
    private final RecipeRepository recipeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, CategoryRepository categoryRepository,
                           CuisineRepository cuisineRepository, IngredientRepository ingredientRepository,
                           UnitRepository unitRepository, TagRepository tagRepository,
                           RecipeRepository recipeRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.cuisineRepository = cuisineRepository;
        this.ingredientRepository = ingredientRepository;
        this.unitRepository = unitRepository;
        this.tagRepository = tagRepository;
        this.recipeRepository = recipeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        log.info("База пустая — добавляю тестовые данные");

        // Пользователи (пароли сразу хэшируются)
        User admin = user("admin", "admin@recipes.local", "admin123", Role.ADMIN, "Администратор");
        User author = user("author", "author@recipes.local", "author123", Role.AUTHOR, "Шеф Иван");
        User regular = user("user", "user@recipes.local", "user123", Role.USER, "Анна");

        // Категории
        Category soups = category("Супы", "Первые блюда: борщи, щи, крем-супы");
        Category salads = category("Салаты", "Овощные, мясные и праздничные салаты");
        Category mains = category("Горячие блюда", "Мясо, рыба, гарниры и паста");
        Category bakery = category("Выпечка", "Пироги, хлеб, хачапури");
        Category desserts = category("Десерты", "Сладкое к чаю");
        Category breakfasts = category("Завтраки", "Блины, каши, омлеты");

        // Кухни
        Cuisine russian = cuisine("Русская", "Россия");
        Cuisine italian = cuisine("Итальянская", "Италия");
        Cuisine georgian = cuisine("Грузинская", "Грузия");
        Cuisine japanese = cuisine("Японская", "Япония");
        cuisine("Французская", "Франция");

        // Единицы измерения
        Unit gram = unit("Грамм", "г");
        unit("Килограмм", "кг");
        Unit ml = unit("Миллилитр", "мл");
        Unit piece = unit("Штука", "шт");
        Unit tbsp = unit("Столовая ложка", "ст. л.");
        Unit tsp = unit("Чайная ложка", "ч. л.");

        // Ингредиенты
        Ingredient potato = ingredient("Картофель", 77);
        Ingredient beet = ingredient("Свёкла", 43);
        Ingredient cabbage = ingredient("Капуста белокочанная", 27);
        Ingredient carrot = ingredient("Морковь", 41);
        Ingredient onion = ingredient("Лук репчатый", 41);
        Ingredient beef = ingredient("Говядина", 187);
        Ingredient flour = ingredient("Мука пшеничная", 364);
        Ingredient egg = ingredient("Яйцо куриное", 157);
        Ingredient milk = ingredient("Молоко", 52);
        Ingredient sugar = ingredient("Сахар", 399);
        Ingredient butter = ingredient("Масло сливочное", 748);
        Ingredient spaghetti = ingredient("Спагетти", 371);
        Ingredient bacon = ingredient("Бекон", 541);
        Ingredient parmesan = ingredient("Пармезан", 392);
        Ingredient suluguni = ingredient("Сыр сулугуни", 286);
        Ingredient rice = ingredient("Рис", 344);
        Ingredient salmon = ingredient("Лосось", 208);
        Ingredient cucumber = ingredient("Огурец", 15);
        Ingredient tomato = ingredient("Помидор", 20);
        Ingredient salt = ingredient("Соль", 0);

        // Теги
        Tag quick = tag("Быстро");
        Tag holiday = tag("Праздничное");
        Tag vegetarian = tag("Вегетарианское");
        Tag kids = tag("Для детей");
        tag("Острое");

        // Рецепты
        Recipe borsch = recipe("Борщ классический",
                "Наваристый борщ на говяжьем бульоне со свёклой и капустой. Ещё вкуснее на следующий день.",
                150, 6, Difficulty.MEDIUM, soups, russian, author);
        ing(borsch, beef, "500", gram);
        ing(borsch, beet, "300", gram);
        ing(borsch, cabbage, "300", gram);
        ing(borsch, potato, "400", gram);
        ing(borsch, carrot, "1", piece);
        ing(borsch, onion, "1", piece);
        ing(borsch, salt, "1", tsp);
        step(borsch, "Залейте говядину 3 л холодной воды, доведите до кипения, снимите пену и варите 1,5 часа.");
        step(borsch, "Свёклу натрите на крупной тёрке и потушите 10 минут на сковороде.");
        step(borsch, "Добавьте в бульон нарезанный картофель и нашинкованную капусту, варите 15 минут.");
        step(borsch, "Обжарьте лук с морковью, переложите в кастрюлю вместе со свёклой, посолите.");
        step(borsch, "Варите ещё 10 минут и дайте настояться под крышкой 20 минут.");
        borsch.getTags().add(holiday);
        review(borsch, regular, 5, "Как у бабушки! Сварила на всю семью.");
        review(borsch, admin, 4, "Хороший рецепт, я добавляю немного чеснока в конце.");
        recipeRepository.save(borsch);

        Recipe carbonara = recipe("Паста карбонара",
                "Итальянская паста с беконом, яйцами и пармезаном. Без сливок — по классическому рецепту.",
                25, 2, Difficulty.EASY, mains, italian, author);
        ing(carbonara, spaghetti, "200", gram);
        ing(carbonara, bacon, "120", gram);
        ing(carbonara, egg, "2", piece);
        ing(carbonara, parmesan, "50", gram);
        ing(carbonara, salt, "1", tsp);
        step(carbonara, "Отварите спагетти в подсоленной воде до состояния аль денте.");
        step(carbonara, "Обжарьте нарезанный бекон до золотистого цвета.");
        step(carbonara, "Смешайте яйца с тёртым пармезаном.");
        step(carbonara, "Смешайте горячую пасту с беконом, снимите с огня и быстро вмешайте яичную смесь.");
        carbonara.getTags().add(quick);
        review(carbonara, regular, 5, "Готово за 20 минут, очень вкусно.");
        recipeRepository.save(carbonara);

        Recipe pancakes = recipe("Тонкие блины на молоке",
                "Тонкие кружевные блины на молоке — к сметане, варенью или с начинкой.",
                40, 4, Difficulty.EASY, breakfasts, russian, admin);
        ing(pancakes, milk, "500", ml);
        ing(pancakes, egg, "2", piece);
        ing(pancakes, flour, "200", gram);
        ing(pancakes, sugar, "1", tbsp);
        ing(pancakes, butter, "30", gram);
        step(pancakes, "Взбейте яйца с сахаром и щепоткой соли, влейте половину молока.");
        step(pancakes, "Всыпьте муку и размешайте до однородности, затем влейте остальное молоко.");
        step(pancakes, "Добавьте растопленное масло, дайте тесту постоять 15 минут.");
        step(pancakes, "Жарьте на разогретой сковороде по 1 минуте с каждой стороны.");
        pancakes.getTags().add(vegetarian);
        pancakes.getTags().add(kids);
        recipeRepository.save(pancakes);

        Recipe khachapuri = recipe("Хачапури по-аджарски",
                "Лодочка из дрожжевого теста с сыром, яйцом и сливочным маслом.",
                90, 2, Difficulty.HARD, bakery, georgian, author);
        ing(khachapuri, flour, "300", gram);
        ing(khachapuri, milk, "150", ml);
        ing(khachapuri, suluguni, "300", gram);
        ing(khachapuri, egg, "2", piece);
        ing(khachapuri, butter, "40", gram);
        step(khachapuri, "Замесите дрожжевое тесто на тёплом молоке и оставьте на 1 час.");
        step(khachapuri, "Разделите тесто на две части и раскатайте в овалы.");
        step(khachapuri, "Выложите тёртый сулугуни, сформируйте лодочки и выпекайте 15 минут при 220 °C.");
        step(khachapuri, "Вбейте в центр яйцо, верните в духовку на 3 минуты, перед подачей положите масло.");
        khachapuri.getTags().add(holiday);
        khachapuri.getTags().add(vegetarian);
        recipeRepository.save(khachapuri);

        Recipe salad = recipe("Салат из свежих овощей",
                "Простой летний салат из огурцов и помидоров с луком.",
                10, 2, Difficulty.EASY, salads, russian, author);
        ing(salad, cucumber, "2", piece);
        ing(salad, tomato, "2", piece);
        ing(salad, onion, "0.5", piece);
        ing(salad, salt, "0.5", tsp);
        step(salad, "Нарежьте огурцы и помидоры дольками, лук — тонкими полукольцами.");
        step(salad, "Посолите, перемешайте и заправьте маслом по вкусу.");
        salad.getTags().add(quick);
        salad.getTags().add(vegetarian);
        recipeRepository.save(salad);

        Recipe salmonRice = recipe("Лосось с рисом",
                "Запечённый лосось с рисом в японском стиле.",
                35, 2, Difficulty.MEDIUM, mains, japanese, author);
        ing(salmonRice, salmon, "300", gram);
        ing(salmonRice, rice, "150", gram);
        ing(salmonRice, salt, "0.5", tsp);
        step(salmonRice, "Промойте рис до прозрачной воды и отварите 15 минут.");
        step(salmonRice, "Посолите лосось и запекайте 15 минут при 200 °C.");
        step(salmonRice, "Подавайте лосось на рисе.");
        recipeRepository.save(salmonRice);

        regular.getFavorites().add(borsch);
        regular.getFavorites().add(carbonara);

        log.info("Тестовые данные добавлены. Вход: admin/admin123, author/author123, user/user123");
    }

    private User user(String username, String email, String rawPassword, Role role, String displayName) {
        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        UserProfile profile = new UserProfile();
        profile.setDisplayName(displayName);
        u.setProfile(profile);
        return userRepository.save(u);
    }

    private Category category(String name, String description) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(description);
        return categoryRepository.save(c);
    }

    private Cuisine cuisine(String name, String country) {
        Cuisine c = new Cuisine();
        c.setName(name);
        c.setCountry(country);
        return cuisineRepository.save(c);
    }

    private Unit unit(String name, String shortName) {
        Unit u = new Unit();
        u.setName(name);
        u.setShortName(shortName);
        return unitRepository.save(u);
    }

    private Ingredient ingredient(String name, int calories) {
        Ingredient i = new Ingredient();
        i.setName(name);
        i.setCaloriesPer100g(calories);
        return ingredientRepository.save(i);
    }

    private Tag tag(String name) {
        Tag t = new Tag();
        t.setName(name);
        return tagRepository.save(t);
    }

    private Recipe recipe(String title, String description, int minutes, int servings, Difficulty difficulty,
                          Category category, Cuisine cuisine, User author) {
        Recipe r = new Recipe();
        r.setTitle(title);
        r.setDescription(description);
        r.setCookingTimeMinutes(minutes);
        r.setServings(servings);
        r.setDifficulty(difficulty);
        r.setCategory(category);
        r.setCuisine(cuisine);
        r.setAuthor(author);
        return r;
    }

    private void ing(Recipe recipe, Ingredient ingredient, String amount, Unit unit) {
        RecipeIngredient ri = new RecipeIngredient();
        ri.setRecipe(recipe);
        ri.setIngredient(ingredient);
        ri.setAmount(new BigDecimal(amount));
        ri.setUnit(unit);
        recipe.getIngredients().add(ri);
    }

    private void step(Recipe recipe, String text) {
        RecipeStep s = new RecipeStep();
        s.setRecipe(recipe);
        s.setStepNumber(recipe.getSteps().size() + 1);
        s.setInstruction(text);
        recipe.getSteps().add(s);
    }

    private void review(Recipe recipe, User author, int rating, String comment) {
        Review r = new Review();
        r.setRecipe(recipe);
        r.setAuthor(author);
        r.setRating(rating);
        r.setComment(comment);
        recipe.getReviews().add(r);
    }
}
