import java.sql.*;
import java.util.*;

// ================== DATABASE CONNECTION ==================
class DBConnection {
    static final String URL      = "jdbc:mysql://localhost:3306/online";
    static final String USER     = "root";
    static final String PASSWORD = "Dhana@2007";
    static {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException e) {
            try { Class.forName("com.mysql.jdbc.Driver"); }
            catch (ClassNotFoundException ex) {
                System.out.println("X MySQL Driver not found! Add mysql-connector.jar to classpath.");
            }
        }
    }
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

// ================== SESSION MANAGER ==================
class SessionManager {
    static Set<Integer> loggedInCustomers = new HashSet<>();
    public static void loginCustomer(int id)   { loggedInCustomers.add(id); }
    public static void logoutCustomer(int id)  { loggedInCustomers.remove(id); }
    public static int  getLoggedInCount()      { return loggedInCustomers.size(); }
    public static void showLoggedInCustomers() { System.out.println("Online IDs: " + loggedInCustomers); }
}

// ================== CUSTOMER DAO ==================
class CustomerDAO {
    Scanner sc = new Scanner(System.in);

    public void registerCustomer() throws SQLException {
        System.out.print("Full Name     : "); String name    = sc.nextLine();
        System.out.print("Email         : "); String email   = sc.nextLine();
        System.out.print("Mobile        : "); String mobile  = sc.nextLine();
        System.out.print("Address       : "); String address = sc.nextLine();
        System.out.print("Pin Code      : "); String pincode = sc.nextLine();
        System.out.print("Username      : "); String user    = sc.nextLine();
        System.out.print("Password      : "); String pass    = sc.nextLine();
        System.out.print("Confirm Pass  : "); String confirm = sc.nextLine();

        if (name.trim().isEmpty() || user.trim().isEmpty() || pass.trim().isEmpty()) {
            System.out.println("X Please fill all required fields."); return;
        }
        if (!pass.equals(confirm)) { System.out.println("X Passwords do not match!"); return; }

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement chk = con.prepareStatement(
                "SELECT customer_id FROM customers WHERE username=?");
            chk.setString(1, user);
            if (chk.executeQuery().next()) { System.out.println("X Username already taken."); return; }

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO customers(name,email,mobile,address,pincode,username,password) " +
                "VALUES(?,?,?,?,?,?,?)");
            ps.setString(1,name); ps.setString(2,email); ps.setString(3,mobile);
            ps.setString(4,address); ps.setString(5,pincode);
            ps.setString(6,user);   ps.setString(7,pass);
            ps.executeUpdate();
            System.out.println("Registration successful! You can now login.");
        }
    }

    public int loginCustomer() throws SQLException {
        System.out.print("Username : "); String user = sc.nextLine();
        System.out.print("Password : "); String pass = sc.nextLine();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT customer_id, name FROM customers " +
                "WHERE TRIM(username)=? AND TRIM(password)=?");
            ps.setString(1, user.trim()); ps.setString(2, pass.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Welcome back, " + rs.getString("name") + "!");
                return rs.getInt("customer_id");
            }
            System.out.println("X Invalid username or password.");
            return -1;
        }
    }

    /**
     * Mirrors GUISwing buildCustProfile() — shows 6 fields:
     * Mirrors GUISwing buildCustProfile() — shows all 8 fields:
     * Name | Email | Mobile | Address | City | State | Pin Code | Username
     */
    public void viewProfile(int cid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM customers WHERE customer_id=?");
            ps.setInt(1, cid); ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("\n=== MY PROFILE ===");
                System.out.println("Name     : " + safeStr(rs, "name",     "—"));
                System.out.println("Email    : " + safeStr(rs, "email",    "—"));
                System.out.println("Mobile   : " + safeStr(rs, "mobile",   "—"));
                System.out.println("Address  : " + safeStr(rs, "address",  "—"));
                System.out.println("City     : " + safeStr(rs, "city",     "—"));
                System.out.println("State    : " + safeStr(rs, "state",    "—"));
                System.out.println("Pin Code : " + safeStr(rs, "pincode",  "—"));
                System.out.println("Username : " + safeStr(rs, "username", "—"));
            }
        }
    }

    /**
     * Update delivery address — mirrors GUISwing buildAddressPanel() saveBtn
     * and showAddressConfirmDialog() confirmBtn.
     *
     * Required fields : name, address, pincode
     * Optional fields : mobile, city, state
     *
     * Tries the full UPDATE with city+state columns first.
     * Falls back gracefully if those columns don't exist yet in the DB —
     * stores everything concatenated into the address field instead.
     */
    public void updateAddress(int cid, String name, String mobile,
                               String address, String city, String state, String pincode)
            throws SQLException {
        if (name    == null || name.trim().isEmpty())    { System.out.println("X Full Name is required.");    return; }
        if (address == null || address.trim().isEmpty()) { System.out.println("X Street Address is required."); return; }
        if (pincode == null || pincode.trim().isEmpty()) { System.out.println("X Pin Code is required.");      return; }

        String n  = name.trim();
        String m  = (mobile  != null) ? mobile.trim()  : "";
        String ad = address.trim();
        String ct = (city    != null) ? city.trim()    : "";
        String st = (state   != null) ? state.trim()   : "";
        String p  = pincode.trim();
        // Fallback full address used if city/state columns don't exist
        String fullAddr = ad
            + (!ct.isEmpty() ? ", " + ct : "")
            + (!st.isEmpty() ? ", " + st : "");

        try (Connection con = DBConnection.getConnection()) {
            try {
                PreparedStatement ps = con.prepareStatement(
                    "UPDATE customers SET name=?,mobile=?,address=?,city=?,state=?,pincode=? " +
                    "WHERE customer_id=?");
                ps.setString(1,n); ps.setString(2,m); ps.setString(3,ad);
                ps.setString(4,ct); ps.setString(5,st); ps.setString(6,p);
                ps.setInt(7, cid);
                System.out.println(ps.executeUpdate() > 0
                    ? "✓ Address updated successfully!" : "X Customer not found.");
            } catch (SQLException sqlEx) {
                // Fallback — city/state columns may not exist yet
                PreparedStatement ps = con.prepareStatement(
                    "UPDATE customers SET name=?,mobile=?,address=?,pincode=? WHERE customer_id=?");
                ps.setString(1,n); ps.setString(2,m); ps.setString(3,fullAddr);
                ps.setString(4,p); ps.setInt(5, cid);
                System.out.println(ps.executeUpdate() > 0
                    ? "✓ Address updated! (Tip: run ALTER TABLE to add city/state columns)"
                    : "X Customer not found.");
            }
        }
    }

    private String safeStr(ResultSet rs, String col, String def) {
        try { String v = rs.getString(col); return v != null ? v : def; }
        catch (Exception e) { return def; }
    }
}

// ================== ADMIN DAO ==================
class AdminDAO {
    Scanner sc = new Scanner(System.in);
    public boolean loginAdmin() throws SQLException {
        System.out.print("Admin Username : "); String user = sc.nextLine();
        System.out.print("Admin Password : "); String pass = sc.nextLine();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM admin WHERE TRIM(username)=? AND TRIM(password)=?");
            ps.setString(1, user.trim()); ps.setString(2, pass.trim());
            if (ps.executeQuery().next()) {
                System.out.println("Admin Login Successful!");
                return true;
            }
            System.out.println("X Invalid admin credentials.");
            return false;
        }
    }
}

// ================== PRODUCT DAO ==================
class ProductDAO {

    /**
     * Valid categories matching GUISwing category dropdown exactly:
     *   Men | Women | Electronics | Other
     */
    private static final Set<String> VALID_CATEGORIES =
        new LinkedHashSet<>(Arrays.asList("Men", "Women", "Electronics", "Other"));

    public void addProduct(String name, double price, int stock, String category) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO products(name,price,stock,category) VALUES(?,?,?,?)");
            ps.setString(1,name); ps.setDouble(2,price);
            ps.setInt(3,stock);   ps.setString(4,category);
            ps.executeUpdate();
            System.out.println("Product added successfully!");
        }
    }

    /**
     * Lists all products ordered by category then product_id —
     * mirrors GUISwing buildCustProducts() default query.
     */
    public void viewProducts() throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT * FROM products ORDER BY category, product_id");
            System.out.println("\nID         Name                Price        Stock      Category");
            System.out.println("--------------------------------------------------------------");
            while (rs.next()) {
                String cat = safeStr(rs, "category", "General");
                System.out.printf("%-10d %-19s Rs.%-9.2f %-10d %-10s\n",
                    rs.getInt("product_id"), rs.getString("name"),
                    rs.getDouble("price"), rs.getInt("stock"), cat);
            }
        }
    }

    /**
     * Mirrors GUISwing category-filter buttons:
     *   Men | Women | Electronics | Other
     */
    public void viewByCategory(String category) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM products WHERE category=? ORDER BY product_id");
            ps.setString(1, category); ResultSet rs = ps.executeQuery();
            System.out.println("\n[ Category: " + category + " ]");
            System.out.println("ID         Name                Price        Stock");
            System.out.println("--------------------------------------------------");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-10d %-19s Rs.%-9.2f %-10d\n",
                    rs.getInt("product_id"), rs.getString("name"),
                    rs.getDouble("price"), rs.getInt("stock"));
            }
            if (!found) System.out.println("No products found in this category.");
        }
    }

    /**
     * Mirrors GUISwing search bar — filters by name LIKE %keyword%
     */
    public void searchProducts(String keyword) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM products WHERE name LIKE ? ORDER BY product_id");
            ps.setString(1, "%" + keyword + "%"); ResultSet rs = ps.executeQuery();
            System.out.println("\n[ Search: \"" + keyword + "\" ]");
            System.out.println("ID         Name                Price        Stock      Category");
            System.out.println("--------------------------------------------------------------");
            boolean found = false;
            while (rs.next()) {
                found = true;
                String cat = safeStr(rs, "category", "");
                System.out.printf("%-10d %-19s Rs.%-9.2f %-10d %-10s\n",
                    rs.getInt("product_id"), rs.getString("name"),
                    rs.getDouble("price"), rs.getInt("stock"), cat);
            }
            if (!found) System.out.println("No products found.");
        }
    }

    /**
     * Combined category + keyword search —
     * mirrors GUISwing buildCustProducts() / buildAdminProducts() loader logic.
     */
    public void searchByKeywordAndCategory(String keyword, String category) throws SQLException {
        boolean allCat = category == null || category.equalsIgnoreCase("All") || category.isEmpty();
        boolean hasKw  = keyword  != null && !keyword.trim().isEmpty();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps;
            if      (allCat && !hasKw) {
                ps = con.prepareStatement("SELECT * FROM products ORDER BY category, product_id");
            } else if (!allCat && !hasKw) {
                ps = con.prepareStatement("SELECT * FROM products WHERE category=? ORDER BY product_id");
                ps.setString(1, category);
            } else if (allCat) {
                ps = con.prepareStatement("SELECT * FROM products WHERE name LIKE ? ORDER BY product_id");
                ps.setString(1, "%" + keyword + "%");
            } else {
                ps = con.prepareStatement(
                    "SELECT * FROM products WHERE category=? AND name LIKE ? ORDER BY product_id");
                ps.setString(1, category); ps.setString(2, "%" + keyword + "%");
            }
            ResultSet rs = ps.executeQuery();
            System.out.println("\n[ Category: " + (allCat ? "All" : category) +
                               " | Keyword: " + (hasKw ? keyword : "—") + " ]");
            System.out.println("ID         Name                Price        Stock      Category");
            System.out.println("--------------------------------------------------------------");
            boolean found = false;
            while (rs.next()) {
                found = true;
                String cat = safeStr(rs, "category", "");
                System.out.printf("%-10d %-19s Rs.%-9.2f %-10d %-10s\n",
                    rs.getInt("product_id"), rs.getString("name"),
                    rs.getDouble("price"), rs.getInt("stock"), cat);
            }
            if (!found) System.out.println("No products found.");
        }
    }

    public void updateProduct(int id, String name, double price, int stock, String category)
            throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE products SET name=?,price=?,stock=?,category=? WHERE product_id=?");
            ps.setString(1,name); ps.setDouble(2,price); ps.setInt(3,stock);
            ps.setString(4,category); ps.setInt(5,id);
            System.out.println(ps.executeUpdate() > 0 ? "Product updated!" : "X Product not found!");
        }
    }

    public void deleteProduct(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM products WHERE product_id=?");
            ps.setInt(1, id);
            System.out.println(ps.executeUpdate() > 0 ? "Product deleted!" : "X Product not found!");
        }
    }

    public int getStock(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT stock FROM products WHERE product_id=?");
            ps.setInt(1, id); ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt("stock") : 0;
        }
    }

    /** Print valid category choices — mirrors GUISwing category dropdown. */
    public static void printCategories() {
        System.out.println("Categories: " + String.join(" / ", VALID_CATEGORIES));
    }

    private String safeStr(ResultSet rs, String col, String def) {
        try { String v = rs.getString(col); return v != null ? v : def; }
        catch (Exception e) { return def; }
    }
}

// ================== WISHLIST DAO ==================
class WishlistDAO {

    /**
     * Checks if a product is already wishlisted —
     * mirrors GUISwing wishBtn initial state detection (SELECT 1 FROM wishlist).
     */
    public boolean isWishlisted(int cid, int pid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM wishlist WHERE customer_id=? AND product_id=?");
            ps.setInt(1, cid); ps.setInt(2, pid);
            return ps.executeQuery().next();
        }
    }

    /**
     * Toggle wishlist — mirrors GUISwing wishBtn action:
     *   if already wishlisted → DELETE (remove), else → INSERT IGNORE (add).
     */
    public void toggleWishlist(int cid, int pid) throws SQLException {
        if (isWishlisted(cid, pid)) {
            removeFromWishlist(cid, pid);
        } else {
            addToWishlist(cid, pid);
        }
    }

    /**
     * Mirrors GUISwing INSERT IGNORE INTO wishlist.
     */
    public void addToWishlist(int cid, int pid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT IGNORE INTO wishlist(customer_id,product_id) VALUES(?,?)");
            ps.setInt(1,cid); ps.setInt(2,pid); ps.executeUpdate();
            System.out.println("Added to wishlist!");
        }
    }

    /**
     * Mirrors GUISwing DELETE FROM wishlist WHERE customer_id=? AND product_id=?.
     */
    public void removeFromWishlist(int cid, int pid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM wishlist WHERE customer_id=? AND product_id=?");
            ps.setInt(1,cid); ps.setInt(2,pid);
            System.out.println(ps.executeUpdate() > 0 ? "Removed from wishlist!" : "X Not in wishlist.");
        }
    }

    /**
     * Mirrors GUISwing buildWishlist() JOIN query.
     * Shows: product_id | name | price | stock | category
     */
    public void viewWishlist(int cid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT p.product_id, p.name, p.price, p.stock, p.category " +
                "FROM wishlist w JOIN products p ON w.product_id=p.product_id " +
                "WHERE w.customer_id=? ORDER BY w.wishlist_id DESC");
            ps.setInt(1, cid); ResultSet rs = ps.executeQuery();
            System.out.println("\n=== MY WISHLIST ===");
            System.out.println("ID         Name                Price        Stock      Category");
            System.out.println("--------------------------------------------------------------");
            boolean any = false;
            while (rs.next()) {
                any = true;
                String cat = safeStr(rs, "category", "General");
                String stk = rs.getInt("stock") > 0
                    ? "In Stock (" + rs.getInt("stock") + ")" : "Out of Stock";
                System.out.printf("%-10d %-19s Rs.%-9.2f %-18s %-10s\n",
                    rs.getInt("product_id"), rs.getString("name"),
                    rs.getDouble("price"), stk, cat);
            }
            if (!any) System.out.println("  Wishlist is empty.");
        }
    }

    private String safeStr(ResultSet rs, String col, String def) {
        try { String v = rs.getString(col); return v != null ? v : def; }
        catch (Exception e) { return def; }
    }
}

// ================== COUPON DAO ==================
class CouponDAO {

    public void addCoupon(String code, double disc, double minP, boolean active) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO coupons(coupon_code,discount_percent,min_purchase_amount,is_active) " +
                "VALUES(?,?,?,?)");
            ps.setString(1,code); ps.setDouble(2,disc);
            ps.setDouble(3,minP); ps.setBoolean(4,active);
            ps.executeUpdate(); System.out.println("Coupon added!");
        }
    }

    /** All coupons — admin buildAdminCoupons() table view. */
    public void viewAllCoupons() throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM coupons");
            System.out.println("\nID         Code           Discount%   MinPurchase    Active");
            System.out.println("------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-10d %-14s %-11.1f Rs.%-12.2f %-6s\n",
                    rs.getInt("coupon_id"), rs.getString("coupon_code"),
                    rs.getDouble("discount_percent"), rs.getDouble("min_purchase_amount"),
                    rs.getBoolean("is_active") ? "Yes" : "No");
            }
        }
    }

    /**
     * Active-only coupons — mirrors GUISwing buildCouponsView() which shows:
     *   coupon_code | discount_percent | min_purchase_amount   (WHERE is_active=true)
     */
    public void viewActiveCoupons() throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT * FROM coupons WHERE is_active=true");
            System.out.println("\n+============================================+");
            System.out.println("|       AVAILABLE DISCOUNT COUPONS           |");
            System.out.println("+============================================+");
            System.out.printf("| %-14s  %-10s  %-12s |%n", "Code", "Discount%", "Min Purchase");
            System.out.println("+============================================+");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("| %-14s  %-9.1f%%  Rs.%-9.0f |%n",
                    rs.getString("coupon_code"),
                    rs.getDouble("discount_percent"),
                    rs.getDouble("min_purchase_amount"));
            }
            if (!any) System.out.println("| No active coupons available.              |");
            System.out.println("+============================================+");
            System.out.println("Tip: Copy a coupon code and apply it at checkout.");
        }
    }

    public void updateCoupon(int id, String code, double disc, double minP, boolean active)
            throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE coupons SET coupon_code=?,discount_percent=?," +
                "min_purchase_amount=?,is_active=? WHERE coupon_id=?");
            ps.setString(1,code); ps.setDouble(2,disc); ps.setDouble(3,minP);
            ps.setBoolean(4,active); ps.setInt(5,id);
            System.out.println(ps.executeUpdate() > 0 ? "Coupon updated!" : "X Not found!");
        }
    }

    public void deleteCoupon(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM coupons WHERE coupon_id=?");
            ps.setInt(1, id);
            System.out.println(ps.executeUpdate() > 0 ? "Coupon deleted!" : "X Not found!");
        }
    }

    /**
     * Validates and applies a coupon — mirrors GUISwing applyCouponBtn logic exactly:
     *   1. Coupon must exist
     *   2. Coupon must be active (is_active = true)
     *   3. Cart total must be >= min_purchase_amount
     * Returns the discount AMOUNT (0 if invalid/not applicable).
     */
    public double applyCoupon(String code, double cartTotal) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT discount_percent, min_purchase_amount, is_active " +
                "FROM coupons WHERE coupon_code=?");
            ps.setString(1, code.trim()); ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                System.out.println("  ✗ Invalid coupon code."); return 0;
            }
            if (!rs.getBoolean("is_active")) {
                System.out.println("  ✗ Coupon is not active."); return 0;
            }
            double minP = rs.getDouble("min_purchase_amount");
            double disc = rs.getDouble("discount_percent");
            if (cartTotal < minP) {
                System.out.printf("  ✗ Min purchase Rs.%.2f required. Cart total: Rs.%.2f%n",
                    minP, cartTotal);
                return 0;
            }
            double amount = cartTotal * (disc / 100.0);
            System.out.printf("  ✓ Coupon \"%s\" applied! %.1f%% off = Rs.%.2f discount%n",
                code, disc, amount);
            return amount;
        }
    }
}

// ================== CART DAO ==================
class CartDAO {

    /**
     * Adds qty of product pid to the customer's cart and deducts stock.
     * Mirrors GUISwing addToCart() exactly — upserts cart row, decrements products.stock.
     */
    public void addToCart(int cid, int pid, int qty) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            // Stock availability check (mirrors GUISwing addBtn stock check)
            PreparedStatement sp = con.prepareStatement(
                "SELECT stock FROM products WHERE product_id=?");
            sp.setInt(1, pid); ResultSet sr = sp.executeQuery();
            if (!sr.next()) { System.out.println("X Product not found!"); return; }
            int available = sr.getInt("stock");
            if (available < qty) {
                System.out.println("X Only " + available + " in stock! Cannot add " + qty + "."); return;
            }
            // Upsert cart row
            PreparedStatement chk = con.prepareStatement(
                "SELECT quantity FROM cart WHERE customer_id=? AND product_id=?");
            chk.setInt(1,cid); chk.setInt(2,pid); ResultSet cr = chk.executeQuery();
            if (cr.next()) {
                PreparedStatement up = con.prepareStatement(
                    "UPDATE cart SET quantity=quantity+? WHERE customer_id=? AND product_id=?");
                up.setInt(1,qty); up.setInt(2,cid); up.setInt(3,pid); up.executeUpdate();
            } else {
                PreparedStatement ins = con.prepareStatement(
                    "INSERT INTO cart(customer_id,product_id,quantity) VALUES(?,?,?)");
                ins.setInt(1,cid); ins.setInt(2,pid); ins.setInt(3,qty); ins.executeUpdate();
            }
            // Decrement stock
            PreparedStatement stk = con.prepareStatement(
                "UPDATE products SET stock=stock-? WHERE product_id=?");
            stk.setInt(1,qty); stk.setInt(2,pid); stk.executeUpdate();
            System.out.println("Added to cart! (Qty: " + qty + ")");
        }
    }

    /**
     * Adds exactly 1 unit — mirrors GUISwing plusBtn (stepper +) action in buildCartItemCard.
     * Checks available stock before adding.
     */
    public void addOneToCart(int cid, int pid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement sp = con.prepareStatement(
                "SELECT stock FROM products WHERE product_id=?");
            sp.setInt(1, pid); ResultSet sr = sp.executeQuery();
            if (!sr.next() || sr.getInt("stock") < 1) {
                System.out.println("X No more stock available!"); return;
            }
        }
        addToCart(cid, pid, 1);
        System.out.println("  Cart quantity increased by 1.");
    }

    /**
     * Removes exactly 1 unit — mirrors GUISwing minusBtn (stepper −) action.
     * If qty in cart becomes 0, the item is removed from the cart row.
     */
    public void removeOneFromCart(int cid, int pid) throws SQLException {
        removeFromCart(cid, pid, 1);
        System.out.println("  Cart quantity decreased by 1.");
    }

    /**
     * Removes qty of product pid from cart and restores stock.
     * Mirrors GUISwing removeFromCart() and removeAllBtn exactly:
     *   - if qty >= current cart qty → DELETE row, restore all stock
     *   - else → reduce qty, restore partial stock
     */
    public void removeFromCart(int cid, int pid, int qty) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement chk = con.prepareStatement(
                "SELECT quantity FROM cart WHERE customer_id=? AND product_id=?");
            chk.setInt(1,cid); chk.setInt(2,pid); ResultSet cr = chk.executeQuery();
            if (!cr.next()) { System.out.println("X Product not in cart!"); return; }
            int cur = cr.getInt("quantity");
            if (qty >= cur) {
                con.prepareStatement(
                    "DELETE FROM cart WHERE customer_id=" + cid + " AND product_id=" + pid)
                   .executeUpdate();
                PreparedStatement stk = con.prepareStatement(
                    "UPDATE products SET stock=stock+? WHERE product_id=?");
                stk.setInt(1, cur); stk.setInt(2, pid); stk.executeUpdate();
                System.out.println("Product removed from cart.");
            } else {
                PreparedStatement up = con.prepareStatement(
                    "UPDATE cart SET quantity=quantity-? WHERE customer_id=? AND product_id=?");
                up.setInt(1,qty); up.setInt(2,cid); up.setInt(3,pid); up.executeUpdate();
                PreparedStatement stk = con.prepareStatement(
                    "UPDATE products SET stock=stock+? WHERE product_id=?");
                stk.setInt(1,qty); stk.setInt(2,pid); stk.executeUpdate();
                System.out.println("Quantity reduced in cart.");
            }
        }
    }

    /**
     * View cart with subtotals — mirrors GUISwing buildCustCart() and updateCartTotal().
     * Shows: Product ID | Name | Qty | Unit Price | Subtotal
     * Also shows cart total and 10% discount hint (if total > Rs.2000).
     */
    public void viewCart(int cid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT p.product_id, p.name, c.quantity, p.price, p.stock " +
                "FROM cart c JOIN products p ON c.product_id=p.product_id " +
                "WHERE c.customer_id=?");
            ps.setInt(1, cid); ResultSet rs = ps.executeQuery();
            System.out.println("\n=== MY CART ===");
            System.out.println("ProdID     Name                Qty    Unit Price   Subtotal");
            System.out.println("------------------------------------------------------------");
            boolean empty = true; double total = 0;
            while (rs.next()) {
                empty = false;
                double sub = rs.getDouble("price") * rs.getInt("quantity");
                total += sub;
                System.out.printf("%-10d %-19s %-6d Rs.%-9.2f Rs.%.2f\n",
                    rs.getInt("product_id"), rs.getString("name"),
                    rs.getInt("quantity"), rs.getDouble("price"), sub);
            }
            if (empty) {
                System.out.println("  Cart is empty.");
            } else {
                System.out.printf("%nCart Total: Rs.%.2f", total);
                if (total > 2000)
                    System.out.printf("  (10%% discount will be applied at checkout — saves Rs.%.2f)",
                        total * 0.10);
                System.out.println();
            }
        }
    }

    /**
     * Clears ALL items from the cart AND restores stock for each item —
     * mirrors GUISwing clearAllBtn action in buildCustCart() which:
     *   1. Iterates cart items, restores stock for each
     *   2. Then DELETE FROM cart WHERE customer_id=?
     *
     * NOTE: This is different from the internal clearCart(con, cid) used after placeOrder,
     * which does NOT restore stock (stock was already deducted at add-to-cart time and
     * order_items records the purchase).
     */
    public void clearCartWithStockRestore(int cid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            // Step 1: restore stock for every cart item
            PreparedStatement sel = con.prepareStatement(
                "SELECT product_id, quantity FROM cart WHERE customer_id=?");
            sel.setInt(1, cid); ResultSet rs = sel.executeQuery();
            while (rs.next()) {
                PreparedStatement stk = con.prepareStatement(
                    "UPDATE products SET stock=stock+? WHERE product_id=?");
                stk.setInt(1, rs.getInt("quantity"));
                stk.setInt(2, rs.getInt("product_id"));
                stk.executeUpdate();
            }
            // Step 2: delete all cart rows
            PreparedStatement del = con.prepareStatement(
                "DELETE FROM cart WHERE customer_id=?");
            del.setInt(1, cid); del.executeUpdate();
            System.out.println("Cart cleared! Stock restored for all items.");
        }
    }

    /**
     * Internal cart clear used after a successful order placement —
     * does NOT restore stock (stock was already consumed by the order).
     * Mirrors GUISwing placeOrder() DELETE FROM cart after order commit.
     */
    public void clearCartAfterOrder(int cid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM cart WHERE customer_id=?");
            ps.setInt(1, cid); ps.executeUpdate();
        }
    }

    public double getCartTotal(int cid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT SUM(c.quantity*p.price) as total FROM cart c " +
                "JOIN products p ON c.product_id=p.product_id WHERE c.customer_id=?");
            ps.setInt(1, cid); ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getDouble("total") : 0;
        }
    }

    public List<int[]> getCartItems(int cid) throws SQLException {
        List<int[]> items = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT product_id, quantity FROM cart WHERE customer_id=?");
            ps.setInt(1, cid); ResultSet rs = ps.executeQuery();
            while (rs.next())
                items.add(new int[]{rs.getInt("product_id"), rs.getInt("quantity")});
        }
        return items;
    }
}

// ================== ORDER DAO ==================
class OrderDAO {
    private CouponDAO couponDAO = new CouponDAO();
    private CartDAO   cartDAO   = new CartDAO();

    /**
     * Places an order — mirrors GUISwing placeOrder() transaction exactly.
     *
     * Payment mode values matching GUISwing dialogs:
     *   "Cash on Delivery"
     *   "Online Payment (Card)"
     *   "Online Payment (PhonePe)"
     *   "Online Payment (UPI)"
     *
     * Discount logic (mirrors GUISwing placeOrder):
     *   baseDisc   = total > 2000 ? total * 0.10 : 0
     *   couponDisc = validated via CouponDAO.applyCoupon()
     *   finalAmt   = total - baseDisc - couponDisc
     *
     * Transaction steps (mirrors GUISwing exactly):
     *   1. Compute total from cart items
     *   2. Apply base + coupon discounts
     *   3. INSERT INTO orders (status defaults to 'Pending')
     *   4. INSERT INTO order_items for each cart item
     *   5. DELETE FROM cart (stock NOT restored — already deducted at add-to-cart)
     *   6. INSERT INTO billing
     *   7. COMMIT
     */
    public void placeOrder(int cid, String couponCode, String paymentMode) throws SQLException {
        Connection con = DBConnection.getConnection();
        con.setAutoCommit(false);
        try {
            List<int[]> items = cartDAO.getCartItems(cid);
            if (items.isEmpty()) {
                System.out.println("X Cart is empty!");
                con.setAutoCommit(true); con.close(); return;
            }

            // --- Step 1: Calculate subtotal ---
            double total = 0;
            for (int[] item : items) {
                PreparedStatement pp = con.prepareStatement(
                    "SELECT price FROM products WHERE product_id=?");
                pp.setInt(1, item[0]); ResultSet pr = pp.executeQuery();
                if (pr.next()) total += pr.getDouble("price") * item[1];
            }

            // --- Step 2: Discounts ---
            double baseDisc = (total > 2000) ? total * 0.10 : 0;
            if (baseDisc > 0)
                System.out.printf("  10%% base discount applied : Rs.%.2f%n", baseDisc);

            double couponDisc = 0;
            if (couponCode != null && !couponCode.trim().isEmpty())
                couponDisc = couponDAO.applyCoupon(couponCode.trim(), total);

            double finalAmt = total - baseDisc - couponDisc;

            // --- Step 3: Insert order (status = 'Pending') ---
            PreparedStatement oi = con.prepareStatement(
                "INSERT INTO orders(customer_id,total_amount,final_amount,payment_mode,status) " +
                "VALUES(?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            oi.setInt(1, cid);
            oi.setDouble(2, total);
            oi.setDouble(3, finalAmt);
            oi.setString(4, paymentMode != null ? paymentMode : "Cash on Delivery");
            oi.setString(5, "Pending");
            oi.executeUpdate();
            ResultSet gk = oi.getGeneratedKeys(); gk.next();
            int oid = gk.getInt(1);

            // --- Step 4: Insert order_items ---
            for (int[] item : items) {
                PreparedStatement pp2 = con.prepareStatement(
                    "SELECT price FROM products WHERE product_id=?");
                pp2.setInt(1, item[0]); ResultSet pr2 = pp2.executeQuery();
                double price = pr2.next() ? pr2.getDouble("price") : 0;
                PreparedStatement iis = con.prepareStatement(
                    "INSERT INTO order_items(order_id,product_id,quantity,price) VALUES(?,?,?,?)");
                iis.setInt(1,oid); iis.setInt(2,item[0]);
                iis.setInt(3,item[1]); iis.setDouble(4,price);
                iis.executeUpdate();
            }

            // --- Step 5: Clear cart (stock stays deducted — order owns it now) ---
            con.prepareStatement("DELETE FROM cart WHERE customer_id=" + cid).executeUpdate();

            // --- Step 6: Insert billing ---
            PreparedStatement bill = con.prepareStatement(
                "INSERT INTO billing(order_id,subtotal,discount,final_amount) VALUES(?,?,?,?)");
            bill.setInt(1,oid);
            bill.setDouble(2, total);
            bill.setDouble(3, baseDisc + couponDisc);
            bill.setDouble(4, finalAmt);
            bill.executeUpdate();

            // --- Step 7: Commit ---
            con.commit();

            // Success summary — mirrors GUISwing showOrderSuccessDialog() content
            System.out.println("\n  ================================================");
            System.out.println("  ✓  Order Placed Successfully!");
            System.out.println("  ================================================");
            System.out.println("  Order ID       : #" + oid);
            System.out.printf("  Subtotal       : Rs.%.2f%n",       total);
            System.out.printf("  Total Discount : Rs.%.2f%n",       baseDisc + couponDisc);
            System.out.printf("  Final Amount   : Rs.%.2f%n",       finalAmt);
            System.out.println("  Payment Method : " +
                (paymentMode != null ? paymentMode : "Cash on Delivery"));
            System.out.println("  Status         : Pending");
            System.out.println("  ================================================");

        } catch (Exception ex) {
            con.rollback();
            System.out.println("X Transaction failed. Rolling back. Error: " + ex.getMessage());
        } finally {
            con.setAutoCommit(true); con.close();
        }
    }

    /**
     * View all orders — admin buildAdminOrders() table columns:
     *   Order ID | Customer ID | Total | Final | Payment | Status | Date
     */
    public void viewAllOrders() throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT * FROM orders ORDER BY order_id DESC");
            System.out.println("\nOrderID    CustID     Total        Final        Payment              Status     Date");
            System.out.println("------------------------------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-10d %-10d Rs.%-9.2f Rs.%-9.2f %-20s %-10s %s\n",
                    rs.getInt("order_id"),        rs.getInt("customer_id"),
                    rs.getDouble("total_amount"), rs.getDouble("final_amount"),
                    safeStr(rs,"payment_mode","—"),
                    safeStr(rs,"status","Pending"),
                    rs.getTimestamp("order_date"));
            }
        }
    }

    /**
     * Customer's orders — mirrors GUISwing buildCustOrders() table columns:
     *   Order ID | Total (₹) | Final (₹) | Payment | Status | Date
     */
    public void viewCustomerOrders(int cid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM orders WHERE customer_id=? ORDER BY order_id DESC");
            ps.setInt(1, cid); ResultSet rs = ps.executeQuery();
            System.out.println("\n=== MY ORDERS ===");
            System.out.println("OrderID    Total        Final        Payment              Status     Date");
            System.out.println("------------------------------------------------------------------------");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("%-10d Rs.%-9.2f Rs.%-9.2f %-20s %-10s %s\n",
                    rs.getInt("order_id"),
                    rs.getDouble("total_amount"),
                    rs.getDouble("final_amount"),
                    safeStr(rs,"payment_mode","—"),
                    safeStr(rs,"status","Pending"),
                    rs.getTimestamp("order_date"));
            }
            if (!any) System.out.println("  No orders found.");
        }
    }

    /**
     * Customer cancels their own order — mirrors GUISwing cancelBtn in buildCustOrders():
     *   1. Verifies the order belongs to this customer
     *   2. restoreStock() — puts items back into products.stock
     *   3. Deletes order_items, billing, then orders row
     */
    public void cancelOrder(int oid, int cid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement vp = con.prepareStatement(
                "SELECT customer_id FROM orders WHERE order_id=?");
            vp.setInt(1, oid); ResultSet vr = vp.executeQuery();
            if (!vr.next())                      { System.out.println("X Order not found!");  return; }
            if (vr.getInt("customer_id") != cid) { System.out.println("X Not your order!");   return; }
            restoreStock(oid, con);
            con.prepareStatement("DELETE FROM order_items WHERE order_id=" + oid).executeUpdate();
            con.prepareStatement("DELETE FROM billing WHERE order_id=" + oid).executeUpdate();
            PreparedStatement d = con.prepareStatement("DELETE FROM orders WHERE order_id=?");
            d.setInt(1, oid);
            System.out.println(d.executeUpdate() > 0
                ? "✓ Order #" + oid + " cancelled!" : "X Order not found!");
        }
    }

    /**
     * Admin cancels any order — mirrors GUISwing cancelBtn in buildAdminOrders().
     */
    public void cancelOrderAdmin(int oid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            restoreStock(oid, con);
            con.prepareStatement("DELETE FROM order_items WHERE order_id=" + oid).executeUpdate();
            con.prepareStatement("DELETE FROM billing WHERE order_id=" + oid).executeUpdate();
            PreparedStatement d = con.prepareStatement("DELETE FROM orders WHERE order_id=?");
            d.setInt(1, oid);
            System.out.println(d.executeUpdate() > 0
                ? "✓ Order #" + oid + " cancelled!" : "X Order not found!");
        }
    }

    /**
     * Admin marks order as Shipped — mirrors GUISwing shipBtn:
     *   UPDATE orders SET status='Shipped' WHERE order_id=?
     */
    public void markShipped(int oid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE orders SET status='Shipped' WHERE order_id=?");
            ps.setInt(1, oid);
            System.out.println(ps.executeUpdate() > 0
                ? "✓ Order #" + oid + " marked as Shipped!" : "X Order not found!");
        }
    }

    /**
     * Restores product stock from order_items when an order is cancelled —
     * mirrors GUISwing restoreStock() helper used by both customer & admin cancel flows.
     */
    private void restoreStock(int oid, Connection con) throws SQLException {
        PreparedStatement ps = con.prepareStatement(
            "SELECT product_id, quantity FROM order_items WHERE order_id=?");
        ps.setInt(1, oid); ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            PreparedStatement up = con.prepareStatement(
                "UPDATE products SET stock=stock+? WHERE product_id=?");
            up.setInt(1, rs.getInt("quantity"));
            up.setInt(2, rs.getInt("product_id"));
            up.executeUpdate();
        }
    }

    /**
     * Admin dashboard stats — mirrors GUISwing buildAdminStats() four stat cards:
     *   💰 Total Sales | 📦 Total Orders | 🏪 Products | 👥 Online Now
     */
    public void showStats() throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet r1 = con.createStatement().executeQuery(
                "SELECT SUM(final_amount) as s FROM orders");
            ResultSet r2 = con.createStatement().executeQuery(
                "SELECT COUNT(*) as c FROM orders");
            ResultSet r3 = con.createStatement().executeQuery(
                "SELECT COUNT(*) as c FROM products");
            System.out.println("\n===== ADMIN DASHBOARD STATS =====");
            System.out.printf("  Total Sales    : Rs.%.2f%n", r1.next() ? r1.getDouble("s") : 0.0);
            System.out.printf("  Total Orders   : %d%n",      r2.next() ? r2.getInt("c")    : 0);
            System.out.printf("  Total Products : %d%n",      r3.next() ? r3.getInt("c")    : 0);
            System.out.printf("  Online Now     : %d customer(s)%n", SessionManager.getLoggedInCount());
            System.out.println("==================================");
        }
    }

    public void showTotalSales() throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT SUM(final_amount) as s FROM orders");
            System.out.printf("Total Sales: Rs.%.2f%n", rs.next() ? rs.getDouble("s") : 0.0);
        }
    }

    private String safeStr(ResultSet rs, String col, String def) {
        try { String v = rs.getString(col); return v != null ? v : def; }
        catch (Exception e) { return def; }
    }
}

// ================== FEEDBACK DAO ==================
class FeedbackDAO {

    /**
     * Send feedback — mirrors GUISwing buildFeedbackPanel() sendBtn:
     *   Validates subject + message not empty, then
     *   INSERT INTO feedback(customer_id, subject, message)
     */
    public void sendFeedback(int cid, String subject, String message) throws SQLException {
        if (subject == null || subject.trim().isEmpty() ||
            message == null || message.trim().isEmpty()) {
            System.out.println("X Please fill both subject and message."); return;
        }
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO feedback(customer_id,subject,message) VALUES(?,?,?)");
            ps.setInt(1,cid); ps.setString(2,subject.trim()); ps.setString(3,message.trim());
            ps.executeUpdate(); System.out.println("✓ Feedback sent successfully!");
        }
    }

    /**
     * View all feedback — mirrors GUISwing buildAdminFeedback() table columns:
     *   ID | Customer ID | Subject | Message | Date (created_at)
     */
    public void viewAllFeedback() throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT * FROM feedback ORDER BY feedback_id DESC");
            System.out.println("\n=== CUSTOMER FEEDBACK ===");
            System.out.println("ID         CustID     Subject              Message                          Date");
            System.out.println("------------------------------------------------------------------------------");
            boolean any = false;
            while (rs.next()) {
                any = true;
                String subj = safeStr(rs, "subject",    "--");
                String msg  = safeStr(rs, "message",    "--");
                String dat  = safeStr(rs, "created_at", "--");
                System.out.printf("%-10d %-10d %-20s %-32s %s\n",
                    rs.getInt(1), rs.getInt(2),
                    subj.length() > 20 ? subj.substring(0,17) + "..." : subj,
                    msg.length()  > 32 ? msg.substring(0,29)  + "..." : msg,
                    dat);
            }
            if (!any) System.out.println("  No feedback found.");
        }
    }

    private String safeStr(ResultSet rs, String col, String def) {
        try { String v = rs.getString(col); return v != null ? v : def; }
        catch (Exception e) { return def; }
    }
}

// ================== BILLING DAO ==================
class BillingDAO {

    /**
     * View billing receipt for one order — mirrors GUISwing showOrderSuccessDialog() fields:
     *   Order ID | Subtotal | Discount | Final Amount | Payment Mode | Status
     */
    public void viewBilling(int oid) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT b.*, o.payment_mode, o.status FROM billing b " +
                "JOIN orders o ON b.order_id=o.order_id WHERE b.order_id=?");
            ps.setInt(1, oid); ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String pm = safeStr(rs, "payment_mode", "--");
                String st = safeStr(rs, "status",       "Pending");
                System.out.println("\n===== BILLING RECEIPT =====");
                System.out.println("  Order ID     : " + oid);
                System.out.printf("  Subtotal     : Rs.%.2f%n", rs.getDouble("subtotal"));
                System.out.printf("  Discount     : Rs.%.2f%n", rs.getDouble("discount"));
                System.out.printf("  Final Amount : Rs.%.2f%n", rs.getDouble("final_amount"));
                System.out.println("  Payment Mode : " + pm);
                System.out.println("  Status       : " + st);
            } else {
                System.out.println("X No billing record found for Order #" + oid);
            }
        }
    }

    /** All billing records — admin-only. */
    public void viewAllBilling() throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT b.*, o.payment_mode, o.status FROM billing b " +
                "JOIN orders o ON b.order_id=o.order_id ORDER BY b.billing_id DESC");
            System.out.println("\nBillID     OrderID    Subtotal     Discount     Final        Payment              Status");
            System.out.println("------------------------------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-10d %-10d Rs.%-9.2f Rs.%-9.2f Rs.%-9.2f %-20s %s\n",
                    rs.getInt("billing_id"),    rs.getInt("order_id"),
                    rs.getDouble("subtotal"),   rs.getDouble("discount"),
                    rs.getDouble("final_amount"),
                    safeStr(rs,"payment_mode","--"),
                    safeStr(rs,"status","Pending"));
            }
        }
    }

    private String safeStr(ResultSet rs, String col, String def) {
        try { String v = rs.getString(col); return v != null ? v : def; }
        catch (Exception e) { return def; }
    }
}

// ================== CUSTOMER LIST DAO ==================
class CustomerListDAO {
    /**
     * View all registered customers — mirrors GUISwing buildAdminCustomers() columns:
     *   ID | Name | Username | Email | Mobile
     */
    public void viewAllCustomers() throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM customers");
            System.out.println("\n=== REGISTERED CUSTOMERS ===");
            System.out.println("ID         Name                Username       Email                  Mobile");
            System.out.println("--------------------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-10d %-19s %-14s %-22s %-12s\n",
                    rs.getInt("customer_id"),
                    safeStr(rs,"name","—"),     safeStr(rs,"username","—"),
                    safeStr(rs,"email","—"),    safeStr(rs,"mobile","—"));
            }
        }
    }

    private String safeStr(ResultSet rs, String col, String def) {
        try { String v = rs.getString(col); return v != null ? v : def; }
        catch (Exception e) { return def; }
    }
}

// ================== MAIN CLASS ==================
public class online {
    static Scanner         sc          = new Scanner(System.in);
    static CustomerDAO     customerDAO = new CustomerDAO();
    static AdminDAO        adminDAO    = new AdminDAO();
    static ProductDAO      productDAO  = new ProductDAO();
    static CartDAO         cartDAO     = new CartDAO();
    static OrderDAO        orderDAO    = new OrderDAO();
    static CouponDAO       couponDAO   = new CouponDAO();
    static WishlistDAO     wishlistDAO = new WishlistDAO();
    static FeedbackDAO     feedbackDAO = new FeedbackDAO();
    static BillingDAO      billingDAO  = new BillingDAO();
    static CustomerListDAO custListDAO = new CustomerListDAO();

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("    ShopEasy -- Online Shopping System    ");
        System.out.println("==========================================");
        while (true) {
            try {
                System.out.println("\n------ MAIN MENU ------");
                System.out.println("1. Customer Login");
                System.out.println("2. New Customer Registration");
                System.out.println("3. Admin Login");
                System.out.println("4. Exit");
                System.out.print("Enter choice: ");
                int ch = Integer.parseInt(sc.nextLine().trim());
                switch (ch) {
                    case 1 -> customerMenu();
                    case 2 -> { try { customerDAO.registerCustomer(); }
                                catch (Exception e) { System.out.println("X " + e.getMessage()); } }
                    case 3 -> adminMenu();
                    case 4 -> { System.out.println("Thank you for shopping with ShopEasy!"); System.exit(0); }
                    default -> System.out.println("X Invalid choice.");
                }
            } catch (Exception e) { System.out.println("X Error: " + e.getMessage()); }
        }
    }

    // =====================================================================
    // CUSTOMER MENU
    // Mirrors GUISwing customer dashboard sidebar:
    //   Browse Products | My Cart | My Wishlist | My Orders | Coupons | My Profile | Feedback
    // =====================================================================
    static void customerMenu() throws SQLException {
        int cid = customerDAO.loginCustomer();
        if (cid == -1) return;
        SessionManager.loginCustomer(cid);

        while (true) {
            System.out.println("\n--- CUSTOMER MENU ---");
            System.out.println(" 1. Browse All Products");
            System.out.println(" 2. Browse by Category  (Men / Women / Electronics / Other)");
            System.out.println(" 3. Search Products");
            System.out.println(" 4. Search by Category + Keyword");
            System.out.println(" 5. Add to Cart");
            System.out.println(" 6. View Cart");
            System.out.println(" 7. Increase Cart Qty by 1  (+)");
            System.out.println(" 8. Decrease Cart Qty by 1  (−)");
            System.out.println(" 9. Remove All of Item from Cart");
            System.out.println("10. Clear Entire Cart");
            System.out.println("11. View Wishlist");
            System.out.println("12. Toggle Wishlist (Add / Remove)");
            System.out.println("13. View Available Coupons");
            System.out.println("14. Checkout — Cash on Delivery");
            System.out.println("15. Checkout — Online Payment  (Card / PhonePe / UPI)");
            System.out.println("16. My Orders");
            System.out.println("17. Cancel My Order");
            System.out.println("18. My Profile");
            System.out.println("19. My Address  (View / Edit delivery address)");
            System.out.println("20. Send Feedback");
            System.out.println("21. Logout");
            System.out.print("Choice: ");
            int ch;
            try { ch = Integer.parseInt(sc.nextLine().trim()); }
            catch (Exception e) { System.out.println("X Enter a number."); continue; }

            switch (ch) {
                // ---- Browse Products ----
                case 1 -> productDAO.viewProducts();
                case 2 -> {
                    ProductDAO.printCategories();
                    System.out.print("Category: ");
                    productDAO.viewByCategory(sc.nextLine().trim());
                }
                case 3 -> {
                    System.out.print("Keyword: ");
                    productDAO.searchProducts(sc.nextLine().trim());
                }
                case 4 -> {
                    ProductDAO.printCategories();
                    System.out.print("Category (or All): "); String cat4 = sc.nextLine().trim();
                    System.out.print("Keyword (or blank): "); String kw4 = sc.nextLine().trim();
                    productDAO.searchByKeywordAndCategory(kw4, cat4);
                }

                // ---- My Cart ----
                case 5 -> {
                    productDAO.viewProducts();
                    System.out.print("Product ID : "); int pid5 = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Quantity   : "); int qty5 = Integer.parseInt(sc.nextLine().trim());
                    cartDAO.addToCart(cid, pid5, qty5);
                }
                case 6 -> cartDAO.viewCart(cid);
                case 7 -> { // stepper +1 (mirrors GUISwing plusBtn)
                    cartDAO.viewCart(cid);
                    System.out.print("Product ID to increase: ");
                    cartDAO.addOneToCart(cid, Integer.parseInt(sc.nextLine().trim()));
                }
                case 8 -> { // stepper -1 (mirrors GUISwing minusBtn)
                    cartDAO.viewCart(cid);
                    System.out.print("Product ID to decrease: ");
                    cartDAO.removeOneFromCart(cid, Integer.parseInt(sc.nextLine().trim()));
                }
                case 9 -> { // remove all of one product (mirrors GUISwing removeAllBtn)
                    cartDAO.viewCart(cid);
                    System.out.print("Product ID to remove entirely: ");
                    int pid9 = Integer.parseInt(sc.nextLine().trim());
                    try (Connection con = DBConnection.getConnection()) {
                        PreparedStatement qp = con.prepareStatement(
                            "SELECT quantity FROM cart WHERE customer_id=? AND product_id=?");
                        qp.setInt(1, cid); qp.setInt(2, pid9);
                        ResultSet qr = qp.executeQuery();
                        if (qr.next()) cartDAO.removeFromCart(cid, pid9, qr.getInt("quantity"));
                        else System.out.println("X Product not in cart.");
                    }
                }
                case 10 -> { // Clear entire cart (mirrors GUISwing clearAllBtn — restores stock)
                    System.out.print("Clear entire cart and restore stock? (yes/no): ");
                    if (sc.nextLine().trim().equalsIgnoreCase("yes"))
                        cartDAO.clearCartWithStockRestore(cid);
                    else System.out.println("Cancelled.");
                }

                // ---- Wishlist ----
                case 11 -> wishlistDAO.viewWishlist(cid);
                case 12 -> {
                    productDAO.viewProducts();
                    System.out.print("Product ID to toggle wishlist: ");
                    int pid12 = Integer.parseInt(sc.nextLine().trim());
                    boolean was = wishlistDAO.isWishlisted(cid, pid12);
                    wishlistDAO.toggleWishlist(cid, pid12);
                    System.out.println(was ? "  Removed from wishlist." : "  Added to wishlist!");
                }

                // ---- Coupons (mirrors GUISwing buildCouponsView) ----
                case 13 -> couponDAO.viewActiveCoupons();

                // ---- Checkout: Cash on Delivery ----
                case 14 -> {
                    cartDAO.viewCart(cid);
                    System.out.print("Coupon code (press Enter to skip): ");
                    String code14 = sc.nextLine().trim();
                    orderDAO.placeOrder(cid, code14.isEmpty() ? null : code14, "Cash on Delivery");
                }

                // ---- Checkout: Online Payment (Card / PhonePe / UPI) ----
                case 15 -> onlineCheckout(cid);

                // ---- My Orders ----
                case 16 -> orderDAO.viewCustomerOrders(cid);
                case 17 -> {
                    orderDAO.viewCustomerOrders(cid);
                    System.out.print("Order ID to cancel: ");
                    orderDAO.cancelOrder(Integer.parseInt(sc.nextLine().trim()), cid);
                }

                // ---- My Profile ----
                case 18 -> customerDAO.viewProfile(cid);

                // ---- My Address (mirrors GUISwing buildAddressPanel + showAddressConfirmDialog) ----
                case 19 -> {
                    customerDAO.viewProfile(cid);
                    System.out.print("\nDo you want to update your address? (yes/no): ");
                    String ans19 = sc.nextLine().trim();
                    if (ans19.equalsIgnoreCase("yes")) {
                        System.out.print("Full Name      * : "); String n19  = sc.nextLine().trim();
                        System.out.print("Mobile           : "); String m19  = sc.nextLine().trim();
                        System.out.print("Street / Area  * : "); String ad19 = sc.nextLine().trim();
                        System.out.print("City             : "); String ct19 = sc.nextLine().trim();
                        System.out.print("State            : "); String st19 = sc.nextLine().trim();
                        System.out.print("Pin Code       * : "); String p19  = sc.nextLine().trim();
                        customerDAO.updateAddress(cid, n19, m19, ad19, ct19, st19, p19);
                    } else {
                        System.out.println("Address unchanged.");
                    }
                }

                // ---- Feedback ----
                case 20 -> {
                    System.out.print("Subject : "); String subj = sc.nextLine().trim();
                    System.out.print("Message : "); String msg  = sc.nextLine().trim();
                    feedbackDAO.sendFeedback(cid, subj, msg);
                }

                // ---- Logout ----
                case 21 -> {
                    SessionManager.logoutCustomer(cid);
                    System.out.println("Logged out. Goodbye!");
                    return;
                }
                default -> System.out.println("X Invalid choice.");
            }
        }
    }

    /**
     * Online checkout flow — mirrors GUISwing:
     *   showPaymentModeDialog → showOnlineMethodSelector →
     *     showCardPaymentDialog | showPhonePeDialog | showUPIDialog
     */
    static void onlineCheckout(int cid) throws SQLException {
        cartDAO.viewCart(cid);
        System.out.print("Coupon code (press Enter to skip): ");
        String coupon = sc.nextLine().trim();
        if (coupon.isEmpty()) coupon = null;

        System.out.println("\n--- Online Payment Method ---");
        System.out.println("1. Credit / Debit Card  (Visa / MasterCard / RuPay)");
        System.out.println("2. PhonePe              (Fast & secure UPI wallet)");
        System.out.println("3. UPI                  (GPay / BHIM / Paytm & more)");
        System.out.print("Choose method (1-3): ");
        int method;
        try { method = Integer.parseInt(sc.nextLine().trim()); }
        catch (Exception ex) { System.out.println("X Invalid input."); return; }

        switch (method) {

            // ---- Credit / Debit Card (mirrors GUISwing showCardPaymentDialog) ----
            case 1 -> {
                System.out.println("\n--- Credit / Debit Card ---");
                System.out.print("Card Number  (min 12 digits) : "); String cardNum = sc.nextLine().trim();
                System.out.print("Expiry       (MM/YY)         : "); String expiry  = sc.nextLine().trim();
                System.out.print("CVV          (3-4 digits)    : "); String cvv     = sc.nextLine().trim();
                System.out.print("Name on Card                 : "); String name    = sc.nextLine().trim();
                if (cardNum.isEmpty() || expiry.isEmpty() || cvv.isEmpty() || name.isEmpty()) {
                    System.out.println("X Please fill all card details."); return;
                }
                if (cardNum.length() < 12) { System.out.println("X Card number must be at least 12 digits."); return; }
                if (cvv.length() < 3)      { System.out.println("X CVV must be 3 or 4 digits."); return; }
                System.out.println("Processing payment..."); simulateDelay();
                System.out.println("Payment approved!");
                orderDAO.placeOrder(cid, coupon, "Online Payment (Card)");
            }

            // ---- PhonePe (mirrors GUISwing showPhonePeDialog) ----
            case 2 -> {
                System.out.println("\n--- PhonePe Payment ---");
                System.out.print("Registered Mobile Number (10 digits) : "); String mobile = sc.nextLine().trim();
                System.out.print("PhonePe UPI PIN (4 or 6 digits)      : "); String pin    = sc.nextLine().trim();
                if (mobile.isEmpty() || pin.isEmpty()) {
                    System.out.println("X Please enter mobile number and PIN."); return;
                }
                if (mobile.length() != 10) { System.out.println("X Mobile number must be 10 digits."); return; }
                if (pin.length() < 4)      { System.out.println("X PIN must be at least 4 digits."); return; }
                System.out.println("Connecting to PhonePe..."); simulateDelay();
                System.out.println("PhonePe payment approved!");
                orderDAO.placeOrder(cid, coupon, "Online Payment (PhonePe)");
            }

            // ---- UPI (mirrors GUISwing showUPIDialog) ----
            case 3 -> {
                System.out.println("\n--- UPI Payment ---");
                System.out.println("Select UPI App:");
                System.out.println("  1. Google Pay (GPay)");
                System.out.println("  2. BHIM UPI");
                System.out.println("  3. Paytm");
                System.out.println("  4. Amazon Pay");
                System.out.println("  5. Other");
                System.out.print("App choice (1-5): ");
                String[] upiApps = {"Google Pay (GPay)", "BHIM UPI", "Paytm", "Amazon Pay", "Other"};
                int appChoice;
                try { appChoice = Integer.parseInt(sc.nextLine().trim()); }
                catch (Exception ex) { appChoice = 5; }
                String appName = (appChoice >= 1 && appChoice <= 5)
                    ? upiApps[appChoice - 1] : "Other";
                System.out.print("UPI ID (VPA)  e.g. yourname@okaxis : ");
                String upiId = sc.nextLine().trim();
                if (upiId.isEmpty()) { System.out.println("X Please enter your UPI ID."); return; }
                if (!upiId.contains("@")) {
                    System.out.println("X UPI ID must contain '@'  e.g. name@okaxis."); return;
                }
                System.out.println("Sending payment request to " + appName + "..."); simulateDelay();
                System.out.println("UPI payment approved via " + appName + "!");
                orderDAO.placeOrder(cid, coupon, "Online Payment (UPI)");
            }

            default -> System.out.println("X Invalid method choice.");
        }
    }

    // =====================================================================
    // ADMIN MENU
    // Mirrors GUISwing buildAdminDashboard() sidebar sections:
    //   Dashboard | Products | Orders & Shipping | Coupons | Customers | Feedback
    // =====================================================================
    static void adminMenu() throws SQLException {
        if (!adminDAO.loginAdmin()) return;
        while (true) {
            System.out.println("\n--- ADMIN DASHBOARD ---");
            System.out.println(" 1. Dashboard Stats");
            System.out.println(" 2. Add Product");
            System.out.println(" 3. View All Products");
            System.out.println(" 4. Search Products");
            System.out.println(" 5. View by Category");
            System.out.println(" 6. Update Product");
            System.out.println(" 7. Delete Product");
            System.out.println(" 8. View All Orders");
            System.out.println(" 9. Cancel Order");
            System.out.println("10. Mark Order as Shipped");
            System.out.println("11. Manage Coupons");
            System.out.println("12. View All Customers");
            System.out.println("13. Online Customers");
            System.out.println("14. Customer Feedback");
            System.out.println("15. View All Billing");
            System.out.println("16. Total Sales");
            System.out.println("17. Logout");
            System.out.print("Choice: ");
            int ch;
            try { ch = Integer.parseInt(sc.nextLine().trim()); }
            catch (Exception e) { System.out.println("X Enter a number."); continue; }

            switch (ch) {
                case 1  -> orderDAO.showStats();
                case 2  -> {
                    ProductDAO.printCategories();
                    System.out.print("Name     : "); String n2 = sc.nextLine().trim();
                    System.out.print("Price    : "); double p2 = Double.parseDouble(sc.nextLine().trim());
                    System.out.print("Stock    : "); int    s2 = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Category : "); String c2 = sc.nextLine().trim();
                    productDAO.addProduct(n2, p2, s2, c2);
                }
                case 3  -> productDAO.viewProducts();
                case 4  -> { System.out.print("Keyword: "); productDAO.searchProducts(sc.nextLine().trim()); }
                case 5  -> { ProductDAO.printCategories(); System.out.print("Category: "); productDAO.viewByCategory(sc.nextLine().trim()); }
                case 6  -> {
                    productDAO.viewProducts();
                    System.out.print("Product ID   : "); int    id6 = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("New Name     : "); String n6  = sc.nextLine().trim();
                    System.out.print("New Price    : "); double p6  = Double.parseDouble(sc.nextLine().trim());
                    System.out.print("New Stock    : "); int    s6  = Integer.parseInt(sc.nextLine().trim());
                    ProductDAO.printCategories();
                    System.out.print("New Category : "); String c6  = sc.nextLine().trim();
                    productDAO.updateProduct(id6, n6, p6, s6, c6);
                }
                case 7  -> {
                    productDAO.viewProducts();
                    System.out.print("Product ID to delete: ");
                    productDAO.deleteProduct(Integer.parseInt(sc.nextLine().trim()));
                }
                case 8  -> orderDAO.viewAllOrders();
                case 9  -> {
                    orderDAO.viewAllOrders();
                    System.out.print("Order ID to cancel: ");
                    orderDAO.cancelOrderAdmin(Integer.parseInt(sc.nextLine().trim()));
                }
                case 10 -> {
                    orderDAO.viewAllOrders();
                    System.out.print("Order ID to mark Shipped: ");
                    orderDAO.markShipped(Integer.parseInt(sc.nextLine().trim()));
                }
                case 11 -> manageCoupons();
                case 12 -> custListDAO.viewAllCustomers();
                case 13 -> SessionManager.showLoggedInCustomers();
                case 14 -> feedbackDAO.viewAllFeedback();
                case 15 -> billingDAO.viewAllBilling();
                case 16 -> orderDAO.showTotalSales();
                case 17 -> { System.out.println("Admin logged out."); return; }
                default -> System.out.println("X Invalid choice.");
            }
        }
    }

    // =====================================================================
    // COUPON MANAGEMENT SUB-MENU — mirrors GUISwing buildAdminCoupons() CRUD
    // =====================================================================
    static void manageCoupons() throws SQLException {
        while (true) {
            System.out.println("\n--- COUPON MANAGEMENT ---");
            System.out.println("1. Add Coupon");
            System.out.println("2. View All Coupons");
            System.out.println("3. Update Coupon");
            System.out.println("4. Delete Coupon");
            System.out.println("5. Back");
            System.out.print("Choice: ");
            int ch;
            try { ch = Integer.parseInt(sc.nextLine().trim()); }
            catch (Exception e) { System.out.println("X Enter a number."); continue; }
            switch (ch) {
                case 1 -> {
                    System.out.print("Code               : "); String  code   = sc.nextLine().trim();
                    System.out.print("Discount %         : "); double  disc   = Double.parseDouble(sc.nextLine().trim());
                    System.out.print("Min Purchase (Rs.) : "); double  minP   = Double.parseDouble(sc.nextLine().trim());
                    System.out.print("Active (true/false): "); boolean active = Boolean.parseBoolean(sc.nextLine().trim());
                    couponDAO.addCoupon(code, disc, minP, active);
                }
                case 2 -> couponDAO.viewAllCoupons();
                case 3 -> {
                    couponDAO.viewAllCoupons();
                    System.out.print("Coupon ID          : "); int     id     = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("New Code           : "); String  code   = sc.nextLine().trim();
                    System.out.print("New Disc %         : "); double  disc   = Double.parseDouble(sc.nextLine().trim());
                    System.out.print("New Min Purchase   : "); double  minP   = Double.parseDouble(sc.nextLine().trim());
                    System.out.print("Active (true/false): "); boolean active = Boolean.parseBoolean(sc.nextLine().trim());
                    couponDAO.updateCoupon(id, code, disc, minP, active);
                }
                case 4 -> {
                    couponDAO.viewAllCoupons();
                    System.out.print("Coupon ID to delete: ");
                    couponDAO.deleteCoupon(Integer.parseInt(sc.nextLine().trim()));
                }
                case 5 -> { return; }
                default -> System.out.println("X Invalid choice.");
            }
        }
    }

    /**
     * Simulates the 2-second payment processing delay —
     * mirrors GUISwing Timer(2000) used in all payment dialogs.
     */
    static void simulateDelay() {
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
    }
}