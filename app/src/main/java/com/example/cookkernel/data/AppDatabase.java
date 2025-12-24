package com.example.cookkernel.data;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = { RecipeEntity.class }, version = 2)
public abstract class AppDatabase extends RoomDatabase {
    public abstract RecipeDao recipeDao();
}
