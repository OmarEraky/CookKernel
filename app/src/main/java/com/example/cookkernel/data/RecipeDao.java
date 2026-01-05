package com.example.cookkernel.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
 /**
 * @author Munther Moufeed
 */
public interface RecipeDao {
    @Query("SELECT * FROM recipes")
    List<RecipeEntity> getAll();

    @Query("SELECT * FROM recipes WHERE id = :recipeId LIMIT 1")
    RecipeEntity getById(int recipeId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(RecipeEntity recipe);

    @Delete
    void delete(RecipeEntity recipe);

    @Query("DELETE FROM recipes WHERE id = :recipeId")
    void deleteById(int recipeId);
}
