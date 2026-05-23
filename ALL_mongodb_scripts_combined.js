// ============================================================
// StreamVault – All MongoDB Scripts Combined (Phase 3)
// BCS 306 | Canadian University Dubai
// Team: Mohammad Abdullah, Manaal Arshad, Jeremias Shingiro
// ============================================================


// ===========================================================
// SECTION 1: INDEXES
// ===========================================================

db.users.createIndex({ email: 1 }, { unique: true });
db.users.createIndex({ "subscription.status": 1 });
db.users.createIndex({ "preferences.favorite_genres": 1 });

db.content.createIndex({ title: "text", description: "text" });
db.content.createIndex({ genre: 1 });
db.content.createIndex({ type: 1 });
db.content.createIndex({ "availability.countries": 1 });

db.watch_history.createIndex({ user_id: 1, watched_on: -1 });
db.watch_history.createIndex({ content_id: 1 });
db.watch_history.createIndex({ watched_on: -1 });


// ===========================================================
// SECTION 2: CRUD — CREATE
// ===========================================================

// insertOne – users
db.users.insertOne({
    full_name: "Sara Al Mazrouei",
    email: "sara.m@gmail.com",
    date_of_birth: new Date("2000-03-15"),
    country: "UAE",
    join_date: new Date(),
    is_active: true,
    subscription: { plan_name: "Standard", status: "active" },
    preferences: { language: "Arabic", autoplay: true }
});

// insertOne – content
db.content.insertOne({
    title: "Black Adam",
    type: "Movie",
    genre: ["Action", "Adventure"],
    language: "English",
    release_year: 2022,
    duration_minutes: 125,
    age_rating: "PG-13",
    description: "A new anti-hero from ancient times is unleashed",
    availability: { countries: ["UAE", "USA", "India", "Pakistan"] },
    cast: ["Dwayne Johnson", "Pierce Brosnan"]
});

// insertMany – watch_history
db.watch_history.insertMany([
    {
        user_id: ObjectId("648a1f2e3c4d5e6f7a8b9c01"),
        content_id: ObjectId("648a1f2e3c4d5e6f7a8b9c10"),
        watched_on: new Date("2025-04-10"),
        progress_percentage: 100,
        completed: true,
        device: "Smart TV",
        watch_time_minutes: 155
    },
    {
        user_id: ObjectId("648a1f2e3c4d5e6f7a8b9c02"),
        content_id: ObjectId("648a1f2e3c4d5e6f7a8b9c11"),
        watched_on: new Date("2025-04-11"),
        progress_percentage: 45,
        completed: false,
        device: "iPhone",
        watch_time_minutes: 60
    }
]);


// ===========================================================
// SECTION 3: CRUD — READ
// ===========================================================

// find() – active subscribers
db.users.find(
    { "subscription.status": "active" },
    { full_name: 1, email: 1, "subscription.plan_name": 1, _id: 0 }
);

// find() + $regex – search content by keyword
db.content.find({
    title: { $regex: "heist", $options: "i" }
});

// find() + $text – full-text search
db.content.find({
    $text: { $search: "action thriller" }
});


// ===========================================================
// SECTION 4: CRUD — UPDATE
// ===========================================================

// $set – update subscription and preferences
db.users.updateOne(
    { email: "sara.m@gmail.com" },
    {
        $set: {
            "subscription.plan_name": "Premium",
            "subscription.status": "active",
            "preferences.autoplay": false
        }
    }
);

// $inc – increment view counter
db.content.updateOne(
    { title: "Money Heist" },
    { $inc: { total_views: 1 } }
);

// $push – add genre to favorites
db.users.updateOne(
    { email: "sara.m@gmail.com" },
    { $push: { "preferences.favorite_genres": "Crime" } }
);


// ===========================================================
// SECTION 5: CRUD — DELETE
// ===========================================================

// deleteOne – remove a user account
db.users.deleteOne({ email: "sara.m@gmail.com" });

// deleteMany – purge old watch history
db.watch_history.deleteMany({
    watched_on: { $lt: new Date("2024-01-01") }
});

// $pull – remove a genre from favorites
db.users.updateOne(
    { email: "sara.m@gmail.com" },
    { $pull: { "preferences.favorite_genres": "Horror" } }
);


// ===========================================================
// SECTION 6: AGGREGATION PIPELINES
// ===========================================================

// Pipeline 1: Top-10 content by completion rate
db.watch_history.aggregate([
    { $match: { completed: true } },
    { $group: {
        _id: "$content_id",
        total_completions: { $sum: 1 },
        avg_progress: { $avg: "$progress_percentage" }
    }},
    { $lookup: { from: "content", localField: "_id", foreignField: "_id", as: "content_info" }},
    { $unwind: "$content_info" },
    { $project: {
        title: "$content_info.title",
        type: "$content_info.type",
        total_completions: 1,
        avg_progress: { $round: ["$avg_progress", 1] }
    }},
    { $sort: { total_completions: -1 } },
    { $limit: 10 }
]);

// Pipeline 2: Genre popularity by country
db.watch_history.aggregate([
    { $lookup: { from: "content", localField: "content_id", foreignField: "_id", as: "content_data" }},
    { $unwind: "$content_data" },
    { $unwind: "$content_data.genre" },
    { $lookup: { from: "users", localField: "user_id", foreignField: "_id", as: "user_data" }},
    { $unwind: "$user_data" },
    { $group: {
        _id: { country: "$user_data.country", genre: "$content_data.genre" },
        watch_count: { $sum: 1 }
    }},
    { $project: { _id: 0, country: "$_id.country", genre: "$_id.genre", watch_count: 1 }},
    { $sort: { country: 1, watch_count: -1 } }
]);

// Pipeline 3: Churn-risk users (inactive 30+ days)
const thirtyDaysAgo = new Date();
thirtyDaysAgo.setDate(thirtyDaysAgo.getDate() - 30);
const activeUsers = db.watch_history.distinct("user_id", { watched_on: { $gte: thirtyDaysAgo } });

db.users.aggregate([
    { $match: { _id: { $nin: activeUsers }, "subscription.status": "active" }},
    { $lookup: { from: "watch_history", localField: "_id", foreignField: "user_id", as: "history" }},
    { $project: {
        full_name: 1,
        email: 1,
        "subscription.plan_name": 1,
        last_watched: { $max: "$history.watched_on" },
        total_watches: { $size: "$history" }
    }},
    { $sort: { last_watched: 1 } }
]);
