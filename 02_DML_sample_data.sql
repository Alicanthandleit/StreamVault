-- ============================================================
-- StreamVault – DML Script (Phase 2 Sample Data)
-- BCS 306 | Canadian University Dubai
-- ============================================================

USE streamvault;

-- Users (mix of UAE locals and expats)
INSERT INTO Users (full_name, email, date_of_birth, country) VALUES
('Abdullah Al Mansoori','abdullah.m98@gmail.com','1998-04-12','UAE'),
('Aisha Khan','aisha.k21@hotmail.com','2001-09-03','Pakistan'),
('Omar Al Dhaheri','omar_dh@gmail.com','1997-02-18','UAE'),
('Fatima Al Marri','fatima.marri@mail.com','1999-11-25','UAE'),
('Rohan Patel','rohan88@gmail.com','1996-06-10','India'),
('Zainab Hussain','zainab.hussain@yahoo.com','2000-01-14','Pakistan'),
('Yousef Al Kaabi','yk.kaabi@gmail.com','1995-08-30','UAE'),
('Priya Sharma','priya.sharma90@gmail.com','1994-03-22','India'),
('Hassan Hammadi','hassan.h@gmail.com','1998-12-05','UAE'),
('Ali Raza','ali786@gmail.com','1997-07-19','Pakistan');

-- Subscription Plans
INSERT INTO Subscription_Plans (plan_name, monthly_price, max_streams, resolution_limit, has_downloads) VALUES
('Basic',19.99,1,'720p',false),
('Standard',29.99,2,'1080p',true),
('Premium',49.99,4,'4K',true),
('Student Lite',9.99,1,'720p',false),
('Family Pack',59.99,5,'4K',true),
('Mobile Saver',14.50,1,'480p',false),
('Pro Stream',39.99,3,'1440p',true),
('Ultra HD',69.99,6,'8K',true),
('Weekend Pass',5.00,1,'720p',false),
('Annual Gold',480.00,4,'4K',true);

-- Studios
INSERT INTO Studios (name, country, founded_year) VALUES
('Image Nation','UAE',2008),
('Warner Bros','USA',1923),
('Netflix Originals','USA',1997),
('MBC Studios','Saudi Arabia',1991),
('Zee Entertainment','India',1992),
('Sony Pictures','Japan',1948),
('Rotana Studios','Saudi Arabia',1987),
('HBO','USA',1972),
('Eros International','India',1977),
('twofour54','UAE',2008);

-- Genres
INSERT INTO Genres (name) VALUES
('Action'),('Drama'),('Comedy'),('Thriller'),('Sci-Fi'),
('Romance'),('Horror'),('Adventure'),('Family'),('Crime');

-- Content Items
INSERT INTO Content_Items (title, type, release_year, duration_minutes, language, age_rating, studio_id) VALUES
('Dune','Movie',2021,155,'English','PG-13',2),
('Al Hayba','Series',2017,45,'Arabic','TV-MA',4),
('Dangal','Movie',2016,161,'Hindi','PG-13',5),
('Stranger Things','Series',2016,50,'English','TV-14',3),
('Fast & Furious 7','Movie',2015,137,'English','PG-13',2),
('Friends','Series',1994,22,'English','TV-PG',8),
('Baahubali','Movie',2015,159,'Telugu','PG-13',9),
('Money Heist','Series',2017,45,'Spanish','TV-MA',3),
('Mission Impossible Fallout','Movie',2018,147,'English','PG-13',2),
('Jinn','Series',2019,40,'Arabic','TV-MA',10);

-- Content_Genre
INSERT INTO Content_Genre (content_id, genre_id) VALUES
(1,5),(1,2),(2,2),(2,10),(3,2),(3,8),
(4,5),(4,4),(5,1),(5,8),(6,3),(6,9),
(7,1),(7,8),(8,4),(8,10),(9,1),(9,8),(10,9),(10,4);

-- Episodes (series only)
INSERT INTO Episodes (content_id, season_no, episode_no, title, duration_minutes) VALUES
(2,1,1,'Episode 1',45),(2,1,2,'Episode 2',45),
(4,1,1,'Chapter One',50),(4,1,2,'Chapter Two',50),
(6,1,1,'Pilot',22),(6,1,2,'The One Where It Starts',22),
(8,1,1,'First Heist',45),(8,1,2,'Escape Plan',45),
(10,1,1,'Desert Secrets',40),(10,1,2,'Hidden Truth',40);

-- Subscriptions
INSERT INTO Subscriptions (user_id, plan_id, start_date, end_date, status) VALUES
(1,3,'2025-01-05',NULL,'active'),
(2,4,'2025-02-10',NULL,'active'),
(3,2,'2024-01-01','2025-01-01','expired'),
(4,1,'2025-03-01',NULL,'active'),
(5,5,'2024-06-01','2025-06-01','expired'),
(6,2,'2025-02-20',NULL,'active'),
(7,6,'2025-03-15',NULL,'active'),
(8,7,'2025-04-01',NULL,'active'),
(9,3,'2025-04-10',NULL,'active'),
(10,1,'2024-02-01','2025-02-01','cancelled');

-- Watch History
INSERT INTO Watch_History (user_id, content_id, episode_id, progress_pct, device_type, completed) VALUES
(1,1,NULL,100,'iPhone',true),
(2,2,1,60,'Laptop',false),
(3,3,NULL,100,'Smart TV',true),
(4,4,3,40,'iPad',false),
(5,5,NULL,100,'Smart TV',true),
(6,6,5,80,'Android Phone',false),
(7,7,NULL,100,'Laptop',true),
(8,8,7,50,'Smart TV',false),
(9,9,NULL,100,'iPhone',true),
(10,10,9,70,'Tablet',false);

-- Reviews
INSERT INTO Reviews (user_id, content_id, rating, review_text) VALUES
(1,1,8,'nice movie honestly'),
(2,2,9,'kept me hooked the whole way through'),
(3,3,10,'really good tbh loved every minute'),
(4,4,9,'liked the vibe, great characters'),
(5,5,7,'ok but a bit too much action for me'),
(6,6,8,'easy to watch, good for chilling'),
(7,7,9,'visuals were crazy good'),
(8,8,10,'one of my favs for sure'),
(9,9,8,'solid movie overall'),
(10,10,7,'bit slow at the start but picks up');

-- Payments
INSERT INTO Payments (subscription_id, amount, currency, method, status) VALUES
(1,49.99,'AED','Credit Card','completed'),
(2,9.99,'AED','Apple Pay','completed'),
(3,29.99,'AED','Debit Card','completed'),
(4,19.99,'AED','Credit Card','completed'),
(5,59.99,'AED','PayPal','completed'),
(6,29.99,'AED','Credit Card','completed'),
(7,14.50,'AED','Google Pay','completed'),
(8,39.99,'AED','Debit Card','completed'),
(9,49.99,'AED','Credit Card','completed'),
(10,19.99,'AED','Cash','completed');
