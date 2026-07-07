-- ============================================
-- CSV 数据导入脚本
-- 用法: 在 mysql CLI 中执行 source import_data.sql
-- ============================================

-- 启用本地文件加载
SET GLOBAL local_infile = ON;

-- ============================================
-- 1. 导入 tags.csv → tag 表
-- ============================================
DROP TABLE IF EXISTS _tags_tmp;
CREATE TABLE _tags_tmp (tag_id INT, tag_name VARCHAR(200));

LOAD DATA LOCAL INFILE 'C:/Users/31660/tags.csv'
INTO TABLE _tags_tmp
FIELDS TERMINATED BY ',' ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 ROWS;

TRUNCATE TABLE tag;
INSERT INTO tag (tag_id, tag_name) SELECT tag_id, tag_name FROM _tags_tmp;
DROP TABLE _tags_tmp;
SELECT CONCAT('tags: ', COUNT(*)) AS result FROM tag;

-- ============================================
-- 2. 导入 books.csv → item 表
-- ============================================
DROP TABLE IF EXISTS _books_tmp;
CREATE TABLE _books_tmp (
    book_id INT,
    goodreads_book_id BIGINT,
    best_book_id BIGINT,
    work_id BIGINT,
    books_count INT,
    isbn VARCHAR(20),
    isbn13 VARCHAR(20),
    authors TEXT,
    original_publication_year VARCHAR(10),
    original_title TEXT,
    title TEXT,
    language_code VARCHAR(10),
    average_rating DOUBLE,
    ratings_count INT,
    work_ratings_count INT,
    work_text_reviews_count INT,
    ratings_1 INT,
    ratings_2 INT,
    ratings_3 INT,
    ratings_4 INT,
    ratings_5 INT,
    image_url VARCHAR(500),
    small_image_url VARCHAR(500)
);

LOAD DATA LOCAL INFILE 'C:/Users/31660/books.csv'
INTO TABLE _books_tmp
FIELDS TERMINATED BY ',' ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 ROWS;

-- 清除旧数据并导入
DELETE FROM rating WHERE item_id > 100;
DELETE FROM item;

INSERT INTO item (id, goodreads_book_id, title, category, tags, price,
    cover_url, small_image_url, description, author, publish_date,
    avg_score, rating_count, work_ratings_count, work_text_reviews_count,
    ratings_1, ratings_2, ratings_3, ratings_4, ratings_5, books_count,
    isbn, isbn13, language_code)
SELECT
    book_id,
    goodreads_book_id,
    LEFT(title, 200),
    '',  -- category (will be updated later)
    '',  -- tags (will be updated later)
    0.00,
    image_url,
    small_image_url,
    '',
    LEFT(authors, 100),
    IF(original_publication_year REGEXP '^[0-9]' AND original_publication_year NOT LIKE '%"%',
       MAKEDATE(FLOOR(original_publication_year + 0), 1),
       NULL),
    average_rating,
    ratings_count,
    work_ratings_count,
    work_text_reviews_count,
    ratings_1, ratings_2, ratings_3, ratings_4, ratings_5,
    books_count,
    LEFT(isbn, 20),
    LEFT(isbn13, 20),
    language_code
FROM _books_tmp;

DROP TABLE _books_tmp;
SELECT CONCAT('items: ', COUNT(*)) AS result FROM item;

-- ============================================
-- 3. 导入 book_tags.csv → book_tag 表
-- ============================================
DROP TABLE IF EXISTS _book_tags_tmp;
CREATE TABLE _book_tags_tmp (
    goodreads_book_id BIGINT,
    tag_id INT,
    count INT
);

LOAD DATA LOCAL INFILE 'C:/Users/31660/book_tags.csv'
INTO TABLE _book_tags_tmp
FIELDS TERMINATED BY ',' ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 ROWS;

TRUNCATE TABLE book_tag;
INSERT INTO book_tag (goodreads_book_id, tag_id, count)
SELECT goodreads_book_id, tag_id, count FROM _book_tags_tmp;
DROP TABLE _book_tags_tmp;
SELECT CONCAT('book_tags: ', COUNT(*)) AS result FROM book_tag;

-- ============================================
-- 4. 导入 to_read.csv → to_read 表
-- ============================================
DROP TABLE IF EXISTS _to_read_tmp;
CREATE TABLE _to_read_tmp (
    user_id BIGINT,
    book_id BIGINT
);

LOAD DATA LOCAL INFILE 'C:/Users/31660/to_read.csv'
INTO TABLE _to_read_tmp
FIELDS TERMINATED BY ',' ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 ROWS;

TRUNCATE TABLE to_read;
INSERT INTO to_read (user_id, book_id)
SELECT user_id, book_id FROM _to_read_tmp;
DROP TABLE _to_read_tmp;
SELECT CONCAT('to_read: ', COUNT(*)) AS result FROM to_read;

-- ============================================
-- 5. 导入 ratings.csv (前50万条)
-- ============================================
DROP TABLE IF EXISTS _ratings_tmp;
CREATE TABLE _ratings_tmp (
    user_id BIGINT,
    book_id BIGINT,
    rating TINYINT
);

LOAD DATA LOCAL INFILE 'C:/Users/31660/ratings.csv'
INTO TABLE _ratings_tmp
FIELDS TERMINATED BY ',' ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 ROWS;

TRUNCATE TABLE rating;
INSERT INTO rating (user_id, item_id, score)
SELECT t.user_id, t.book_id, t.rating
FROM _ratings_tmp t
INNER JOIN item i ON i.id = t.book_id
LIMIT 500000;
DROP TABLE _ratings_tmp;
SELECT CONCAT('ratings: ', COUNT(*)) AS result FROM rating;

-- ============================================
-- 6. 更新图书标签和分类
-- ============================================
UPDATE item i
SET i.tags = COALESCE((
    SELECT GROUP_CONCAT(tg.tag_name SEPARATOR ',')
    FROM (
        SELECT bt.goodreads_book_id, bt.tag_id, bt.count,
               ROW_NUMBER() OVER (PARTITION BY bt.goodreads_book_id ORDER BY bt.count DESC) as rn
        FROM book_tag bt
        WHERE bt.goodreads_book_id = i.goodreads_book_id
    ) sub
    JOIN tag tg ON tg.tag_id = sub.tag_id
    WHERE sub.rn <= 5
    GROUP BY sub.goodreads_book_id
), '');

UPDATE item i
SET i.category = COALESCE((
    SELECT tg2.tag_name
    FROM book_tag bt2
    JOIN tag tg2 ON bt2.tag_id = tg2.tag_id
    WHERE bt2.goodreads_book_id = i.goodreads_book_id
    ORDER BY bt2.count DESC
    LIMIT 1
), 'other');

-- ============================================
-- 7. 更新评分统计
-- ============================================
UPDATE item i SET
    i.avg_score = COALESCE((SELECT ROUND(AVG(r.score), 1) FROM rating r WHERE r.item_id = i.id), i.avg_score),
    i.rating_count = COALESCE((SELECT COUNT(*) FROM rating r WHERE r.item_id = i.id), 0);

-- ============================================
-- 8. 数据统计
-- ============================================
SELECT 'item' as tbl, COUNT(*) as cnt FROM item
UNION ALL SELECT 'tag', COUNT(*) FROM tag
UNION ALL SELECT 'book_tag', COUNT(*) FROM book_tag
UNION ALL SELECT 'to_read', COUNT(*) FROM to_read
UNION ALL SELECT 'rating', COUNT(*) FROM rating
UNION ALL SELECT 'user', COUNT(*) FROM user;
