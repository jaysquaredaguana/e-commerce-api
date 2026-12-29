
USE sys;

# ---------------------------------------------------------------------- #
# Target DBMS:           MySQL                                           #
# Project name:          BTS x Pickleball                                #
# ---------------------------------------------------------------------- #

DROP DATABASE IF EXISTS bts_court_club;

CREATE DATABASE IF NOT EXISTS bts_court_club;

USE bts_court_club;

# ---------------------------------------------------------------------- #
# Tables                                                                 #
# ---------------------------------------------------------------------- #

CREATE TABLE users (
    user_id INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    hashed_password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id)
);

CREATE TABLE profiles (
    user_id INT NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(200) NOT NULL,
    address VARCHAR(200) NOT NULL,
    city VARCHAR(50) NOT NULL,
    state VARCHAR(50) NOT NULL,
    zip VARCHAR(20) NOT NULL,
    PRIMARY KEY (user_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE categories (
    category_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    PRIMARY KEY (category_id)
);

CREATE TABLE products (
    product_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    category_id INT NOT NULL,
    description TEXT,
    subcategory VARCHAR(20),
    image_url VARCHAR(200),
    stock INT NOT NULL DEFAULT 0,
    featured BOOL NOT NULL DEFAULT 0,
    PRIMARY KEY (product_id),
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
);

CREATE TABLE orders (
    order_id INT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL,
    date DATETIME NOT NULL,
    address VARCHAR(100) NOT NULL,
    city VARCHAR(50) NOT NULL,
    state VARCHAR(50) NOT NULL,
    zip VARCHAR(20) NOT NULL,
    shipping_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    PRIMARY KEY (order_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE order_line_items (
    order_line_item_id INT NOT NULL AUTO_INCREMENT,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    sales_price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL,
    discount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    PRIMARY KEY (order_line_item_id),
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE shopping_cart (
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    PRIMARY KEY (user_id, product_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

# ---------------------------------------------------------------------- #
# Insert                                                                 #
# ---------------------------------------------------------------------- #

/* INSERT Users */

INSERT INTO users (username, hashed_password, role)
VALUES
('user', '$2a$10$NkufUPF3V8dEPSZeo1fzHe9ScBu.LOay9S3N32M84yuUM2OJYEJ/.', 'ROLE_USER'),
('admin', '$2a$10$lfQi9jSfhZZhfS6/Kyzv3u3418IgnWXWDQDk7IbcwlCFPgxg9Iud2', 'ROLE_ADMIN'),
('armyfan', '$2a$10$NkufUPF3V8dEPSZeo1fzHe9ScBu.LOay9S3N32M84yuUM2OJYEJ/.', 'ROLE_USER');

/* INSERT Profiles */

INSERT INTO profiles
(user_id, first_name, last_name, phone, email, address, city, state, zip)
VALUES
(1, 'Tylor', 'Kim', '800-555-1234', 'tylor@email.com', '789 Oak Avenue', 'Dallas', 'TX', '75051'),
(2, 'Store', 'Admin', '800-555-1212', 'admin@email.com', '456 Elm Street', 'Dallas', 'TX', '75052'),
(3, 'Jordan', 'Lee', '800-555-9876', 'jordan@email.com', '123 Birch Parkway', 'Dallas', 'TX', '75051');

/* INSERT Categories */

INSERT INTO categories (name, description)
VALUES
('Paddles', 'Pickleball paddles featuring BTS aesthetics, creative graphics, and court-ready designs.'),
('Apparel', 'Athletic streetwear including oversized tees, hoodies, jerseys, and athleisure.'),
('Accessories', 'Pickleball bags, paddle covers, sweatbands, socks, and other court essentials.'),
('Pickleballs', 'Fun colors and collectible designs.'),
('Footwear', 'Comfortable athletic footwear designed for pickleball and everyday wear.'),
('Collectibles', 'Limited-edition fan-inspired collectibles, keychains, and lifestyle merchandise.');


/* ---------------------------------------------------------------------- */
/* PADDLES (Category 1)                                                   */
/* ---------------------------------------------------------------------- */

INSERT INTO products
(name, price, category_id, description, image_url, stock, featured, subcategory)
VALUES
('Purple Performance Paddle', 89.99, 1, 'Performance pickleball paddle with a sleek purple gradient design.', 'purple-era-paddle.jpg', 30, 1, 'Purple'),
('Lavender Dream Paddle', 79.99, 1, 'Lightweight paddle featuring a soft lavender finish.', 'lavender-dream-paddle.jpg', 25, 1, 'Lavender'),
('Seven Stars Paddle', 94.99, 1, 'Premium paddle with seven original star graphics and a purple colorway.', 'seven-stars-paddle.jpg', 20, 1, 'Purple'),
('Midnight Purple Paddle', 84.99, 1, 'Dark purple paddle with a modern minimalist design.', 'midnight-paddle.jpg', 35, 0, 'Purple'),
('Butterfly Effect Paddle', 99.99, 1, 'Premium paddle with butterfly-inspired artwork.', 'butterfly-paddle.jpg', 15, 1, 'Pink'),
('Forever Young Paddle', 74.99, 1, 'Beginner-friendly paddle with a pastel design.', 'forever-young-paddle.jpg', 40, 0, 'Pastel');


/* ---------------------------------------------------------------------- */
/* APPAREL (Category 2)                                                   */
/* ---------------------------------------------------------------------- */

INSERT INTO products
(name, price, category_id, description, image_url, stock, featured, subcategory)
VALUES
('Purple Court Club Hoodie', 64.99, 2, 'Oversized purple hoodie with Court Club graphics.', 'purple-court-hoodie.jpg', 35, 1, 'Purple'),
('Love Yourself Graphic Tee', 29.99, 2, 'Relaxed-fit graphic tee with an original design.', 'love-yourself-tee.jpg', 50, 1, 'White'),
('Seven Stars Jersey', 44.99, 2, 'Athletic jersey featuring seven stars and purple accents.', 'seven-stars-jersey.jpg', 30, 1, 'Purple'),
('Lavender Pickleball Shorts', 39.99, 2, 'Athletic shorts.', 'lavender-shorts.jpg', 25, 0, 'Lavender'),
('Purple Match Point Shorts', 34.99, 2, 'Lightweight performance shorts for the court.', 'purple-match-shorts.jpg', 40, 0, 'Purple'),
('Butterfly Graphic Tee', 27.99, 2, 'Casual oversized tee with butterfly artwork.', 'butterfly-tee.jpg', 45, 0, 'Pink'),
('ARMY Purple Crewneck', 54.99, 2, 'Purple fan-inspired crewneck sweatshirt with artwork.', 'purple-crewneck.jpg', 30, 1, 'Purple'),
('Court Tank Top', 24.99, 2, 'Breathable athletic tank top.', 'court-crush-tank.jpg', 35, 0, 'White'),
('Dynamite Colorblock Jersey', 42.99, 2, 'Bright colorblock athletic jersey inspired by upbeat pop aesthetics.', 'colorblock-jersey.jpg', 25, 1, 'Multi'),
('Purple Victory Pants', 49.99, 2, 'Stretch athletic pants with an adjustable waist.', 'purple-pants.jpg', 30, 0, 'Purple');


/* ---------------------------------------------------------------------- */
/* ACCESSORIES (Category 3)                                               */
/* ---------------------------------------------------------------------- */

INSERT INTO products
(name, price, category_id, description, image_url, stock, featured, subcategory)
VALUES
('Purple Paddle Cover', 19.99, 3, 'Protective paddle cover with a soft purple finish.', 'purple-paddle-cover.jpg', 50, 1, 'Purple'),
('Seven Star Sports Bag', 49.99, 3, 'Spacious sports bag with seven original star graphics.', 'seven-star-bag.jpg', 25, 1, 'Purple'),
('Lavender Sweatbands', 12.99, 3, 'Matching wristbands for comfortable court play.', 'lavender-sweatbands.jpg', 60, 0, 'Lavender'),
('Purple Court Socks', 14.99, 3, 'Comfortable athletic socks with purple accents.', 'purple-court-socks.jpg', 70, 0, 'Purple'),
('Butterfly Paddle Keychain', 9.99, 3, 'Decorative keychain for your paddle bag.', 'butterfly-keychain.jpg', 80, 1, 'Pink'),
('Match Point Water Bottle', 24.99, 3, 'Reusable insulated water bottle in lavender.', 'match-point-bottle.jpg', 40, 0, 'Lavender'),
('Purple Court Towel', 16.99, 3, 'Soft microfiber towel for pickleball sessions.', 'purple-court-towel.jpg', 45, 0, 'Purple'),
('Starry Night Headband', 11.99, 3, 'Athletic headband with a star-inspired pattern.', 'starry-headband.jpg', 50, 0, 'Black');


/* ---------------------------------------------------------------------- */
/* PICKLEBALLS (Category 4)                                               */
/* ---------------------------------------------------------------------- */

INSERT INTO products
(name, price, category_id, description, image_url, stock, featured, subcategory)
VALUES
('Purple Pop Pickleballs', 14.99, 4, 'Set of three purple pickleballs.', 'purple-pop-balls.jpg', 60, 1, 'Purple'),
('Lavender Dream Ball Set', 19.99, 4, 'Set of six lavender-colored pickleballs.', 'lavender-balls.jpg', 40, 1, 'Lavender'),
('Seven Stars Balls', 17.99, 4, 'Set of four with star-inspired graphics.', 'seven-stars-balls.jpg', 45, 0, 'Purple'),
('Midnight Court Balls', 15.99, 4, 'Set of three standard colored pickleballs.', 'midnight-balls.jpg', 35, 0, 'Green'),
('Pastel Party Pickleballs', 21.99, 4, 'Colorful set of six pastel pickleballs.', 'pastel-balls.jpg', 30, 1, 'Pastel');


/* ---------------------------------------------------------------------- */
/* FOOTWEAR (Category 5)                                                  */
/* ---------------------------------------------------------------------- */

INSERT INTO products
(name, price, category_id, description, image_url, stock, featured, subcategory)
VALUES
('Purple Court Sneakers', 89.99, 5, 'Supportive court sneakers with lavender and white accents.', 'purple-court-sneakers.jpg', 25, 1, 'Purple'),
('Lavender Lightning Shoes', 99.99, 5, 'Athletic shoes featuring a pastel purple colorway.', 'lavender-lightning.jpg', 20, 1, 'Lavender'),
('Pink Match Point Sneakers', 84.99, 5, 'Comfortable sneakers for everyday court style.', 'pink-match-sneakers.jpg', 30, 0, 'Pink'),
('Midnight Court Trainers', 94.99, 5, 'Black and purple athletic trainers.', 'midnight-trainers.jpg', 25, 0, 'Black'),
('Pastel Dream Sneakers', 79.99, 5, 'Lightweight sneakers with pastel color accents.', 'pastel-sneakers.jpg', 35, 0, 'Pastel');


/* ---------------------------------------------------------------------- */
/* COLLECTIBLES (Category 6)                                              */
/* ---------------------------------------------------------------------- */

INSERT INTO products
(name, price, category_id, description, image_url, stock, featured, subcategory)
VALUES
('Seven Stars Keychain Set', 14.99, 6, 'Set of seven star-themed keychains.', 'seven-stars-keychains.jpg', 50, 1, 'Purple'),
('Purple Court Club Sticker Pack', 8.99, 6, 'Collection of pickleball and purple-themed stickers.', 'court-club-stickers.jpg', 100, 1, 'Purple'),
('Butterfly Acrylic Keychain', 11.99, 6, 'Decorative acrylic butterfly keychain.', 'butterfly-keychain.jpg', 60, 0, 'Pink'),
('Lavender Mystery Collectible Box', 24.99, 6, 'Surprise box containing assorted original fan-inspired accessories.', 'mystery-box.jpg', 25, 1, 'Lavender'),
('Purple Court Club Tote Bag', 22.99, 6, 'Reusable canvas tote with Court Club artwork.', 'court-club-tote.jpg', 40, 0, 'Purple'),
('Starry Night Pin Set', 12.99, 6, 'Set of decorative star-shaped enamel-style pins.', 'starry-pins.jpg', 45, 0, 'Multi');


/* ---------------------------------------------------------------------- */
/* SAMPLE SHOPPING CART ITEMS                                             */
/* ---------------------------------------------------------------------- */

INSERT INTO shopping_cart (user_id, product_id, quantity)
VALUES
(1, 1, 1),
(1, 7, 1),
(1, 13, 2),
(3, 3, 1),
(3, 20, 1);

# ---------------------------------------------------------------------- #
# End of Script                                                          #
# ---------------------------------------------------------------------- #
