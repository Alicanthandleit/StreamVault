-- ============================================================
-- StreamVault – All SQL Queries (Phase 2, Q1–Q13)
-- BCS 306 | Canadian University Dubai
-- Team: Mohammad Abdullah, Manaal Arshad, Jeremias Shingiro
-- ============================================================

USE streamvault;

-- -------------------------------------------------------
-- Q1: Simple SELECT – UAE users
-- -------------------------------------------------------
SELECT full_name, email
FROM Users
WHERE country = 'UAE';

-- -------------------------------------------------------
-- Q2: INNER JOIN – Users with subscription plan
-- -------------------------------------------------------
SELECT u.full_name, s.status, p.plan_name
FROM Users u
INNER JOIN Subscriptions s ON u.user_id = s.user_id
INNER JOIN Subscription_Plans p ON s.plan_id = p.plan_id;

-- -------------------------------------------------------
-- Q3: LEFT JOIN – All users including unsubscribed
-- -------------------------------------------------------
SELECT u.full_name, s.subscription_id
FROM Users u
LEFT JOIN Subscriptions s ON u.user_id = s.user_id;

-- -------------------------------------------------------
-- Q4: RIGHT JOIN – All plans including unused ones
-- -------------------------------------------------------
SELECT u.full_name, p.plan_name
FROM Subscriptions s
RIGHT JOIN Subscription_Plans p ON s.plan_id = p.plan_id
LEFT JOIN Users u ON s.user_id = u.user_id;

-- -------------------------------------------------------
-- Q5: 3-Table JOIN – What users are watching and on which device
-- -------------------------------------------------------
SELECT u.full_name, c.title, w.progress_pct, w.device_type
FROM Users u
JOIN Watch_History w ON u.user_id = w.user_id
JOIN Content_Items c ON w.content_id = c.content_id;

-- -------------------------------------------------------
-- Q6: Subquery with IN – Users who left at least one review
-- -------------------------------------------------------
SELECT full_name
FROM Users
WHERE user_id IN (SELECT user_id FROM Reviews);

-- -------------------------------------------------------
-- Q7: Subquery with EXISTS – Content watched at least once
-- -------------------------------------------------------
SELECT title
FROM Content_Items c
WHERE EXISTS (
    SELECT 1 FROM Watch_History w WHERE w.content_id = c.content_id
);

-- -------------------------------------------------------
-- Q8: UNION – UAE and Pakistan users combined
-- -------------------------------------------------------
SELECT full_name, country FROM Users WHERE country = 'UAE'
UNION
SELECT full_name, country FROM Users WHERE country = 'Pakistan';

-- -------------------------------------------------------
-- Q9: Aggregate with GROUP BY – Revenue and subs per plan
-- -------------------------------------------------------
SELECT p.plan_name,
       COUNT(*)       AS total_subs,
       SUM(py.amount) AS total_revenue
FROM Subscription_Plans p
JOIN Subscriptions s  ON p.plan_id = s.plan_id
JOIN Payments py      ON s.subscription_id = py.subscription_id
GROUP BY p.plan_name
ORDER BY total_revenue DESC;

-- -------------------------------------------------------
-- Q10: HAVING – Plans with more than 1 subscriber
-- -------------------------------------------------------
SELECT p.plan_name, COUNT(*) AS total
FROM Subscription_Plans p
JOIN Subscriptions s ON p.plan_id = s.plan_id
GROUP BY p.plan_name
HAVING COUNT(*) > 1;

-- -------------------------------------------------------
-- Q11: Window RANK – Content ranked by average rating
-- -------------------------------------------------------
SELECT c.title,
       AVG(r.rating)                             AS avg_rating,
       RANK() OVER (ORDER BY AVG(r.rating) DESC) AS ranking
FROM Content_Items c
JOIN Reviews r ON c.content_id = r.content_id
GROUP BY c.title;

-- -------------------------------------------------------
-- Q12: Window ROW_NUMBER – Top rated content per language
-- -------------------------------------------------------
SELECT *
FROM (
    SELECT c.title,
           c.language,
           AVG(r.rating) AS avg_rating,
           ROW_NUMBER() OVER (
               PARTITION BY c.language
               ORDER BY AVG(r.rating) DESC
           ) AS rn
    FROM Content_Items c
    JOIN Reviews r ON c.content_id = r.content_id
    GROUP BY c.title, c.language
) ranked
WHERE rn = 1;

-- -------------------------------------------------------
-- Q13: Complex Query – Most active watchers with stats
-- -------------------------------------------------------
SELECT u.full_name,
       COUNT(*)                                             AS total_watches,
       ROUND(AVG(w.progress_pct), 1)                       AS avg_progress,
       SUM(CASE WHEN w.completed = TRUE THEN 1 ELSE 0 END) AS completed_count
FROM Users u
JOIN Watch_History w ON u.user_id = w.user_id
GROUP BY u.full_name
ORDER BY total_watches DESC;
