package com.esct.shopizer.config;

import com.esct.shopizer.model.*;
import com.esct.shopizer.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

    private final MerchantStoreRepository storeRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final CustomerOrderRepository orderRepository;

    public DataSeeder(
            MerchantStoreRepository storeRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            CustomerRepository customerRepository,
            CustomerOrderRepository orderRepository) {
        this.storeRepository = storeRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (storeRepository.count() > 0) {
            return;
        }

        // 1. Merchant Stores
        MerchantStore mainStore = saveStore("KESTREL-EU", "Kestrel Flagship Europe", "EUR", "fr", "ops@kestrel-commerce.eu", "+33 1 86 95 40 10", true);
        MerchantStore tunisStore = saveStore("TUNIS-TECH", "Kestrel Tunis Tech Hub", "TND", "fr", "contact@kestrel-tunis.tn", "+216 71 890 110", true);
        MerchantStore horologyStore = saveStore("KESTREL-LUX", "Kestrel Horology & Atelier", "EUR", "en", "atelier@kestrel-lux.ch", "+41 22 518 09 40", true);

        // 2. Categories
        Category laptops = saveCategory("CAT-LAPTOPS", "Laptops & Workstations", "Flagship developer and creator notebooks", 1, true, mainStore);
        Category phones = saveCategory("CAT-PHONES", "Smartphones", "Unlocked 5G flagship smartphones", 2, true, mainStore);
        Category accessories = saveCategory("CAT-ACC", "Audio & Accessories", "Wireless audio, chargers, and studio mounts", 3, true, mainStore);
        Category outlet = saveCategory("CAT-OUTLET", "Tunis Tech Essentials", "High-demand mobile and desk gear in Tunis", 1, true, tunisStore);
        Category watches = saveCategory("CAT-WATCHES", "Luxury Timepieces", "Swiss mechanical and collector watches", 1, true, horologyStore);
        Category homeDecor = saveCategory("CAT-HOME", "Home & Studio Decor", "Minimalist interior and desk decor", 4, true, mainStore);
        Category fashion = saveCategory("CAT-FASHION", "Footwear & Leather", "Designer sneakers, bags, and travel packs", 5, true, mainStore);
        Category fragrances = saveCategory("CAT-FRAGRANCE", "Fine Fragrances", "Signature eau de parfum and unisex scents", 6, true, mainStore);

        // 3. Real Products with verified CDN images
        Product mbp14 = saveProduct("LAP-APP-MBP14", "Apple MacBook Pro 14\" Space Grey",
                "Apple M1 Pro chip, Liquid Retina XDR display, 16GB unified memory, 512GB SSD",
                "1999.99", 14, true,
                "https://cdn.dummyjson.com/product-images/laptops/apple-macbook-pro-14-inch-space-grey/thumbnail.webp",
                mainStore, Set.of(laptops));

        Product zenbook = saveProduct("LAP-ASU-ZEN15", "Asus Zenbook Pro Duo 15",
                "Dual-screen 4K OLED creator workstation with Intel Core i9 and RTX graphics",
                "1799.99", 4, true,
                "https://cdn.dummyjson.com/product-images/laptops/asus-zenbook-pro-dual-screen-laptop/thumbnail.webp",
                mainStore, Set.of(laptops));

        Product matebook = saveProduct("LAP-HUA-MBX", "Huawei MateBook X Pro",
                "Ultra-slim 3.1K touchscreen ultrabook with magnesium-alloy unibody",
                "1399.99", 18, true,
                "https://cdn.dummyjson.com/product-images/laptops/huawei-matebook-x-pro/thumbnail.webp",
                mainStore, Set.of(laptops));

        Product xps13 = saveProduct("LAP-DEL-XPS13", "Dell XPS 13 9300",
                "Compact 13.4-inch InfinityEdge display, machined aluminum chassis",
                "1499.99", 11, true,
                "https://cdn.dummyjson.com/product-images/laptops/new-dell-xps-13-9300-laptop/thumbnail.webp",
                mainStore, Set.of(laptops));

        Product yoga920 = saveProduct("LAP-LEN-Y920", "Lenovo Yoga 920 Convertible",
                "2-in-1 convertible ultrabook with watchband hinge and active pen support",
                "1099.99", 3, true,
                "https://cdn.dummyjson.com/product-images/laptops/lenovo-yoga-920/thumbnail.webp",
                mainStore, Set.of(laptops));

        Product iphone13Pro = saveProduct("SMA-APP-IP13P", "Apple iPhone 13 Pro",
                "6.1-inch Super Retina XDR ProMotion display, A15 Bionic, triple 12MP Pro camera",
                "1099.99", 22, true,
                "https://cdn.dummyjson.com/product-images/smartphones/iphone-13-pro/thumbnail.webp",
                mainStore, Set.of(phones));

        Product iphoneX = saveProduct("SMA-APP-IPX", "Apple iPhone X",
                "5.8-inch bezel-less OLED Super Retina display with Face ID",
                "899.99", 9, true,
                "https://cdn.dummyjson.com/product-images/smartphones/iphone-x/thumbnail.webp",
                mainStore, Set.of(phones));

        Product oppoA57 = saveProduct("SMA-OPP-A57", "Oppo A57 5G",
                "6.56-inch display, 5000mAh battery with 33W SUPERVOOC fast charging",
                "249.99", 28, true,
                "https://cdn.dummyjson.com/product-images/smartphones/oppo-a57/thumbnail.webp",
                tunisStore, Set.of(outlet));

        Product studioPedestal = saveProduct("MOB-PRO-STU12", "TV Studio Camera Pedestal",
                "Professional-grade hydraulic camera support system for broadcast studios",
                "499.99", 2, true,
                "https://cdn.dummyjson.com/product-images/mobile-accessories/tv-studio-camera-pedestal/thumbnail.webp",
                mainStore, Set.of(accessories));

        Product selfieLamp = saveProduct("MOB-GAD-LAMP", "Clip-On Studio Ring Light",
                "Portable bi-color LED key light for mobile video calls and creator desks",
                "29.99", 45, true,
                "https://cdn.dummyjson.com/product-images/mobile-accessories/selfie-lamp-with-iphone/thumbnail.webp",
                mainStore, Set.of(accessories));

        Product monopod = saveProduct("MOB-TEC-MONO", "Carbon Travel Monopod",
                "Lightweight extendable camera and smartphone stabilizer",
                "39.99", 31, true,
                "https://cdn.dummyjson.com/product-images/mobile-accessories/monopod/thumbnail.webp",
                tunisStore, Set.of(outlet));

        Product longines = saveProduct("WAT-LON-MC01", "Longines Master Collection",
                "Automatic Swiss chronograph with silvered barleycorn dial and alligator strap",
                "1499.99", 7, true,
                "https://cdn.dummyjson.com/product-images/mens-watches/longines-master-collection/thumbnail.webp",
                horologyStore, Set.of(watches));

        Product rolexSub = saveProduct("WAT-ROL-SUB01", "Rolex Submariner Oystersteel",
                "41mm Oystersteel dive watch with Cerachrom bezel and Calibre 3230",
                "13999.99", 2, true,
                "https://cdn.dummyjson.com/product-images/mens-watches/rolex-submariner-watch/thumbnail.webp",
                horologyStore, Set.of(watches));

        Product rolexDatejust = saveProduct("WAT-ROL-DJ41", "Rolex Datejust 41",
                "Iconic Oyster Perpetual timepiece with fluted bezel and Jubilee bracelet",
                "10999.99", 5, true,
                "https://cdn.dummyjson.com/product-images/mens-watches/rolex-datejust/thumbnail.webp",
                horologyStore, Set.of(watches));

        Product rolexMoon = saveProduct("WAT-ROL-MOON", "Rolex Cellini Moonphase",
                "18k Everose gold dress watch with astronomical moonphase indicator",
                "12999.99", 1, true,
                "https://cdn.dummyjson.com/product-images/mens-watches/rolex-cellini-moonphase/thumbnail.webp",
                horologyStore, Set.of(watches));

        Product leatherWatch = saveProduct("WAT-FAS-BRN02", "Heritage Leather Strap Watch",
                "Minimalist brushed-steel case with full-grain brown calfskin strap",
                "149.99", 19, true,
                "https://cdn.dummyjson.com/product-images/mens-watches/brown-leather-belt-watch/thumbnail.webp",
                tunisStore, Set.of(outlet));

        saveProduct("TAB-APP-IPA-159", "iPad Mini 2021 Starlight", "The iPad Mini 2021 in Starlight is a compact and powerful tablet from Apple. Featuring a stunning Retina display, powerful A-series chip, and a sleek design, it offers a premium tablet experience.", "499.99", 47, true, "https://cdn.dummyjson.com/product-images/tablets/ipad-mini-2021-starlight/thumbnail.webp", mainStore, Set.of(laptops));
        saveProduct("TAB-SAM-SAM-160", "Samsung Galaxy Tab S8 Plus Grey", "The Samsung Galaxy Tab S8 Plus in Grey is a high-performance Android tablet by Samsung. With a large AMOLED display, powerful processor, and S Pen support, it's ideal for productivity and entertainment.", "599.99", 62, true, "https://cdn.dummyjson.com/product-images/tablets/samsung-galaxy-tab-s8-plus-grey/thumbnail.webp", mainStore, Set.of(laptops));
        saveProduct("TAB-SAM-SAM-161", "Samsung Galaxy Tab White", "The Samsung Galaxy Tab in White is a sleek and versatile Android tablet. With a vibrant display, long-lasting battery, and a range of features, it offers a great user experience for various tasks.", "349.99", 92, true, "https://cdn.dummyjson.com/product-images/tablets/samsung-galaxy-tab-white/thumbnail.webp", mainStore, Set.of(laptops));
        saveProduct("SUN-FAS-BLA-154", "Black Sun Glasses", "The Black Sun Glasses are a classic and stylish choice, featuring a sleek black frame and tinted lenses. They provide both UV protection and a fashionable look.", "29.99", 60, true, "https://cdn.dummyjson.com/product-images/sunglasses/black-sun-glasses/thumbnail.webp", mainStore, Set.of(accessories));
        saveProduct("SUN-FAS-CLA-155", "Classic Sun Glasses", "The Classic Sun Glasses offer a timeless design with a neutral frame and UV-protected lenses. These sunglasses are versatile and suitable for various occasions.", "24.99", 1, true, "https://cdn.dummyjson.com/product-images/sunglasses/classic-sun-glasses/thumbnail.webp", mainStore, Set.of(accessories));
        saveProduct("SUN-FAS-GRE-156", "Green and Black Glasses", "The Green and Black Glasses feature a bold combination of green and black colors, adding a touch of vibrancy to your eyewear collection. They are both stylish and eye-catching.", "34.99", 24, true, "https://cdn.dummyjson.com/product-images/sunglasses/green-and-black-glasses/thumbnail.webp", mainStore, Set.of(accessories));
        saveProduct("SUN-FAS-PAR-157", "Party Glasses", "The Party Glasses are designed to add flair to your party outfit. With unique shapes or colorful frames, they're perfect for adding a playful touch to your look during celebrations.", "19.99", 86, true, "https://cdn.dummyjson.com/product-images/sunglasses/party-glasses/thumbnail.webp", mainStore, Set.of(accessories));
        saveProduct("SPO-BRD-AME-137", "American Football", "The American Football is a classic ball used in American football games. It is designed for throwing and catching, making it an essential piece of equipment for the sport.", "19.99", 53, true, "https://cdn.dummyjson.com/product-images/sports-accessories/american-football/thumbnail.webp", tunisStore, Set.of(outlet));
        saveProduct("SPO-BRD-BAS-138", "Baseball Ball", "The Baseball Ball is a standard baseball used in baseball games. It features a durable leather cover and is designed for pitching, hitting, and fielding in the game of baseball.", "8.99", 100, true, "https://cdn.dummyjson.com/product-images/sports-accessories/baseball-ball/thumbnail.webp", tunisStore, Set.of(outlet));
        saveProduct("SPO-BRD-BAS-139", "Baseball Glove", "The Baseball Glove is a protective glove worn by baseball players. It is designed to catch and field the baseball, providing players with comfort and control during the game.", "24.99", 22, true, "https://cdn.dummyjson.com/product-images/sports-accessories/baseball-glove/thumbnail.webp", tunisStore, Set.of(outlet));
        saveProduct("SPO-BRD-BAS-140", "Basketball", "The Basketball is a standard ball used in basketball games. It is designed for dribbling, shooting, and passing in the game of basketball, suitable for both indoor and outdoor play.", "14.99", 75, true, "https://cdn.dummyjson.com/product-images/sports-accessories/basketball/thumbnail.webp", tunisStore, Set.of(outlet));
        saveProduct("HOM-BRD-DEC-043", "Decoration Swing", "The Decoration Swing is a charming addition to your home decor. Crafted with intricate details, it adds a touch of elegance and whimsy to any room.", "59.99", 47, true, "https://cdn.dummyjson.com/product-images/home-decoration/decoration-swing/thumbnail.webp", mainStore, Set.of(homeDecor));
        saveProduct("HOM-BRD-FAM-044", "Family Tree Photo Frame", "The Family Tree Photo Frame is a sentimental and stylish way to display your cherished family memories. With multiple photo slots, it tells the story of your loved ones.", "29.99", 77, true, "https://cdn.dummyjson.com/product-images/home-decoration/family-tree-photo-frame/thumbnail.webp", mainStore, Set.of(homeDecor));
        saveProduct("HOM-BRD-HOU-045", "House Showpiece Plant", "The House Showpiece Plant is an artificial plant that brings a touch of nature to your home without the need for maintenance. It adds greenery and style to any space.", "39.99", 28, true, "https://cdn.dummyjson.com/product-images/home-decoration/house-showpiece-plant/thumbnail.webp", mainStore, Set.of(homeDecor));
        saveProduct("HOM-BRD-PLA-046", "Plant Pot", "The Plant Pot is a stylish container for your favorite plants. With a sleek design, it complements your indoor or outdoor garden, adding a modern touch to your plant display.", "14.99", 59, true, "https://cdn.dummyjson.com/product-images/home-decoration/plant-pot/thumbnail.webp", mainStore, Set.of(homeDecor));
        saveProduct("WOM-IWC-ING-190", "IWC Ingenieur Automatic Steel", "The IWC Ingenieur Automatic Steel watch is a durable and sophisticated timepiece. With a stainless steel case and automatic movement, it combines precision and style for watch enthusiasts.", "4999.99", 90, true, "https://cdn.dummyjson.com/product-images/womens-watches/iwc-ingenieur-automatic-steel/thumbnail.webp", horologyStore, Set.of(watches));
        saveProduct("WOM-ROL-ROL-191", "Rolex Cellini Moonphase Women", "The Rolex Cellini Moonphase watch is a masterpiece of horology. Featuring a moon phase complication, it showcases the craftsmanship and elegance that Rolex is renowned for.", "15999.99", 52, true, "https://cdn.dummyjson.com/product-images/womens-watches/rolex-cellini-moonphase/thumbnail.webp", horologyStore, Set.of(watches));
        saveProduct("WOM-ROL-ROL-192", "Rolex Datejust Women", "The Rolex Datejust Women's watch is an iconic timepiece designed for women. With a timeless design and a date complication, it offers both elegance and functionality.", "10999.99", 4, true, "https://cdn.dummyjson.com/product-images/womens-watches/rolex-datejust-women/thumbnail.webp", horologyStore, Set.of(watches));
        saveProduct("WOM-FAS-WAT-193", "Watch Gold for Women", "The Gold Women's Watch is a stunning accessory that combines luxury and style. Featuring a gold-plated case and a chic design, it adds a touch of glamour to any outfit.", "799.99", 0, true, "https://cdn.dummyjson.com/product-images/womens-watches/watch-gold-for-women/thumbnail.webp", horologyStore, Set.of(watches));
        saveProduct("WOM-FAS-BLU-172", "Blue Women's Handbag", "The Blue Women's Handbag is a stylish and spacious accessory for everyday use. With a vibrant blue color and multiple compartments, it combines fashion and functionality.", "49.99", 76, true, "https://cdn.dummyjson.com/product-images/womens-bags/blue-women's-handbag/thumbnail.webp", mainStore, Set.of(fashion));
        saveProduct("WOM-HES-HES-173", "Heshe Women's Leather Bag", "The Heshe Women's Leather Bag is a luxurious and high-quality leather bag for the sophisticated woman. With a timeless design and durable craftsmanship, it's a versatile accessory.", "129.99", 99, true, "https://cdn.dummyjson.com/product-images/womens-bags/heshe-women's-leather-bag/thumbnail.webp", mainStore, Set.of(fashion));
        saveProduct("WOM-PRA-PRA-174", "Prada Women Bag", "The Prada Women Bag is an iconic designer bag that exudes elegance and luxury. Crafted with precision and featuring the Prada logo, it's a statement piece for fashion enthusiasts.", "599.99", 75, true, "https://cdn.dummyjson.com/product-images/womens-bags/prada-women-bag/thumbnail.webp", mainStore, Set.of(fashion));
        saveProduct("WOM-URB-WHI-175", "White Faux Leather Backpack", "The White Faux Leather Backpack is a trendy and practical backpack for the modern woman. With a sleek white design and ample storage space, it's perfect for both casual and on-the-go styles.", "39.99", 39, true, "https://cdn.dummyjson.com/product-images/womens-bags/white-faux-leather-backpack/thumbnail.webp", mainStore, Set.of(fashion));
        saveProduct("MEN-NIK-NIK-088", "Nike Air Jordan 1 Red And Black", "The Nike Air Jordan 1 in Red and Black is an iconic basketball sneaker known for its stylish design and high-performance features, making it a favorite among sneaker enthusiasts and athletes.", "149.99", 7, true, "https://cdn.dummyjson.com/product-images/mens-shoes/nike-air-jordan-1-red-and-black/thumbnail.webp", mainStore, Set.of(fashion));
        saveProduct("MEN-NIK-NIK-089", "Nike Baseball Cleats", "Nike Baseball Cleats are designed for maximum traction and performance on the baseball field. They provide stability and support for players during games and practices.", "79.99", 12, true, "https://cdn.dummyjson.com/product-images/mens-shoes/nike-baseball-cleats/thumbnail.webp", mainStore, Set.of(fashion));
        saveProduct("MEN-PUM-PUM-090", "Puma Future Rider Trainers", "The Puma Future Rider Trainers offer a blend of retro style and modern comfort. Perfect for casual wear, these trainers provide a fashionable and comfortable option for everyday use.", "89.99", 90, true, "https://cdn.dummyjson.com/product-images/mens-shoes/puma-future-rider-trainers/thumbnail.webp", mainStore, Set.of(fashion));
        saveProduct("MEN-OFF-SPO-091", "Sports Sneakers Off White & Red", "The Sports Sneakers in Off White and Red combine style and functionality, making them a fashionable choice for sports enthusiasts. The red and off-white color combination adds a bold and energetic touch.", "119.99", 17, true, "https://cdn.dummyjson.com/product-images/mens-shoes/sports-sneakers-off-white-&-red/thumbnail.webp", mainStore, Set.of(fashion));
        saveProduct("FRA-CAL-CAL-006", "Calvin Klein CK One", "CK One by Calvin Klein is a classic unisex fragrance, known for its fresh and clean scent. It's a versatile fragrance suitable for everyday wear.", "49.99", 29, true, "https://cdn.dummyjson.com/product-images/fragrances/calvin-klein-ck-one/thumbnail.webp", mainStore, Set.of(fragrances));
        saveProduct("FRA-CHA-CHA-007", "Chanel Coco Noir Eau De", "Coco Noir by Chanel is an elegant and mysterious fragrance, featuring notes of grapefruit, rose, and sandalwood. Perfect for evening occasions.", "129.99", 58, true, "https://cdn.dummyjson.com/product-images/fragrances/chanel-coco-noir-eau-de/thumbnail.webp", mainStore, Set.of(fragrances));
        saveProduct("FRA-DIO-DIO-008", "Dior J'adore", "J'adore by Dior is a luxurious and floral fragrance, known for its blend of ylang-ylang, rose, and jasmine. It embodies femininity and sophistication.", "89.99", 98, true, "https://cdn.dummyjson.com/product-images/fragrances/dior-j'adore/thumbnail.webp", mainStore, Set.of(fragrances));
        saveProduct("FRA-DOL-DOL-009", "Dolce Shine Eau de", "Dolce Shine by Dolce & Gabbana is a vibrant and fruity fragrance, featuring notes of mango, jasmine, and blonde woods. It's a joyful and youthful scent.", "69.99", 4, true, "https://cdn.dummyjson.com/product-images/fragrances/dolce-shine-eau-de/thumbnail.webp", mainStore, Set.of(fragrances));

        // 4. Customers
        Customer c1 = saveCustomer("Amine", "Ben Salah", "amine.bensalah@esct.tn", "+216 22 340 112", "18 Avenue Habib Bourguiba", "Tunis", "Tunisia", mainStore);
        Customer c2 = saveCustomer("Salma", "Trabelsi", "salma.trabelsi@isamm.tn", "+216 55 812 904", "42 Rue de la Liberte", "Manouba", "Tunisia", mainStore);
        Customer c3 = saveCustomer("Claire", "Moreau", "claire.moreau@atelier-paris.fr", "+33 6 42 18 77 09", "14 Rue des Martyrs", "Paris", "France", mainStore);
        Customer c4 = saveCustomer("Youssef", "Khelifi", "youssef.khelifi@techmail.tn", "+216 98 411 007", "7 Impasse des Jasmins, La Marsa", "Tunis", "Tunisia", tunisStore);
        Customer c5 = saveCustomer("Mehdi", "Jaziri", "mehdi.jaziri@sfax-dev.tn", "+216 24 709 331", "105 Route de Gremda", "Sfax", "Tunisia", tunisStore);
        Customer c6 = saveCustomer("Marc", "Delacroix", "marc.delacroix@geneva-private.ch", "+41 79 310 44 20", "22 Rue du Rhone", "Geneva", "Switzerland", horologyStore);
        Customer c7 = saveCustomer("Ines", "Bouazizi", "ines.bouazizi@sousse-studio.tn", "+216 50 912 440", "8 Boulevard du 14 Janvier", "Sousse", "Tunisia", mainStore);

        // 5. Orders with realistic timelines & statuses
        createSeedOrder("ORD-2026-1001", OrderStatus.DELIVERED, "18 Avenue Habib Bourguiba, Tunis", LocalDateTime.now().minusDays(6), mainStore, c1,
                List.of(new LineSpec(mbp14, 1), new LineSpec(selfieLamp, 2)));

        createSeedOrder("ORD-2026-1002", OrderStatus.SHIPPED, "42 Rue de la Liberte, Manouba", LocalDateTime.now().minusDays(3), mainStore, c2,
                List.of(new LineSpec(iphone13Pro, 1), new LineSpec(studioPedestal, 1)));

        createSeedOrder("ORD-2026-1003", OrderStatus.CONFIRMED, "14 Rue des Martyrs, Paris", LocalDateTime.now().minusDays(1), mainStore, c3,
                List.of(new LineSpec(zenbook, 1), new LineSpec(xps13, 1)));

        createSeedOrder("ORD-2026-1004", OrderStatus.PENDING, "8 Boulevard du 14 Janvier, Sousse", LocalDateTime.now().minusHours(5), mainStore, c7,
                List.of(new LineSpec(matebook, 1), new LineSpec(iphoneX, 1)));

        createSeedOrder("ORD-2026-1005", OrderStatus.DELIVERED, "7 Impasse des Jasmins, La Marsa", LocalDateTime.now().minusDays(4), tunisStore, c4,
                List.of(new LineSpec(oppoA57, 2), new LineSpec(monopod, 1)));

        createSeedOrder("ORD-2026-1006", OrderStatus.PENDING, "105 Route de Gremda, Sfax", LocalDateTime.now().minusHours(2), tunisStore, c5,
                List.of(new LineSpec(leatherWatch, 2)));

        createSeedOrder("ORD-2026-1007", OrderStatus.CONFIRMED, "22 Rue du Rhone, Geneva", LocalDateTime.now().minusDays(2), horologyStore, c6,
                List.of(new LineSpec(rolexSub, 1), new LineSpec(longines, 1)));

        createSeedOrder("ORD-2026-1008", OrderStatus.CANCELLED, "14 Rue des Martyrs, Paris", LocalDateTime.now().minusDays(5), mainStore, c3,
                List.of(new LineSpec(yoga920, 1)));
    }

    private MerchantStore saveStore(String code, String name, String currency, String lang, String email, String phone, boolean active) {
        MerchantStore s = new MerchantStore();
        s.setCode(code);
        s.setName(name);
        s.setCurrency(currency);
        s.setDefaultLanguage(lang);
        s.setEmail(email);
        s.setPhone(phone);
        s.setActive(active);
        return storeRepository.save(s);
    }

    private Category saveCategory(String code, String name, String desc, int sortOrder, boolean visible, MerchantStore store) {
        Category c = new Category();
        c.setCode(code);
        c.setName(name);
        c.setDescription(desc);
        c.setSortOrder(sortOrder);
        c.setVisible(visible);
        c.setStore(store);
        return categoryRepository.save(c);
    }

    private Product saveProduct(String sku, String name, String desc, String price, int stock, boolean active, String imageUrl, MerchantStore store, Set<Category> categories) {
        Product p = new Product();
        p.setSku(sku);
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(new BigDecimal(price));
        p.setStockQuantity(stock);
        p.setActive(active);
        p.setImageUrl(imageUrl);
        p.setStore(store);
        p.setCategories(categories);
        return productRepository.save(p);
    }

    private Customer saveCustomer(String first, String last, String email, String phone, String address, String city, String country, MerchantStore store) {
        Customer c = new Customer();
        c.setFirstName(first);
        c.setLastName(last);
        c.setEmail(email);
        c.setPhone(phone);
        c.setBillingAddress(address);
        c.setCity(city);
        c.setCountry(country);
        c.setStore(store);
        return customerRepository.save(c);
    }

    private record LineSpec(Product product, int qty) {}

    private void createSeedOrder(String orderNumber, OrderStatus status, String shippingAddress, LocalDateTime date,
                                 MerchantStore store, Customer customer, List<LineSpec> lines) {
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(orderNumber);
        order.setStatus(status);
        order.setShippingAddress(shippingAddress);
        order.setOrderDate(date);
        order.setStore(store);
        order.setCustomer(customer);

        BigDecimal total = BigDecimal.ZERO;
        for (LineSpec line : lines) {
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(line.product());
            item.setQuantity(line.qty());
            item.setUnitPrice(line.product().getPrice());
            BigDecimal lineTotal = line.product().getPrice().multiply(BigDecimal.valueOf(line.qty()));
            item.setLineTotal(lineTotal);
            order.getItems().add(item);
            total = total.add(lineTotal);
        }
        order.setTotalAmount(total);
        orderRepository.save(order);
    }
}
