package com.puzzlegrinder.data.db;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile PlayerDao _playerDao;

  private volatile LeaderboardDao _leaderboardDao;

  private volatile CompletedPuzzleDao _completedPuzzleDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `player_profile` (`id` INTEGER NOT NULL, `displayName` TEXT NOT NULL, `gold` INTEGER NOT NULL, `totalSolved` INTEGER NOT NULL, `commonSolved` INTEGER NOT NULL, `rareSolved` INTEGER NOT NULL, `epicSolved` INTEGER NOT NULL, `legendarySolved` INTEGER NOT NULL, `commonSkipped` INTEGER NOT NULL, `rareSkipped` INTEGER NOT NULL, `epicSkipped` INTEGER NOT NULL, `legendarySkipped` INTEGER NOT NULL, `fastestCommonMs` INTEGER NOT NULL, `fastestRareMs` INTEGER NOT NULL, `fastestEpicMs` INTEGER NOT NULL, `fastestLegendaryMs` INTEGER NOT NULL, `totalGoldEarned` INTEGER NOT NULL, `skipTokens` INTEGER NOT NULL, `lastSkipRegenTime` INTEGER NOT NULL, `unlockedTypes` TEXT NOT NULL, `activeColorTheme` TEXT NOT NULL, `activeSkin` TEXT NOT NULL, `purchasedItems` TEXT NOT NULL, `activePuzzleType` TEXT NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `leaderboard_entry` (`displayName` TEXT NOT NULL, `totalSolved` INTEGER NOT NULL, `legendarySolved` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`displayName`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `completed_puzzles` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `seed` INTEGER NOT NULL, `rarity` TEXT NOT NULL, `puzzleType` TEXT NOT NULL, `goldEarned` INTEGER NOT NULL, `solveTimeMs` INTEGER NOT NULL, `completedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '2274bbb71950de1b7966438673bcd86b')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `player_profile`");
        db.execSQL("DROP TABLE IF EXISTS `leaderboard_entry`");
        db.execSQL("DROP TABLE IF EXISTS `completed_puzzles`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsPlayerProfile = new HashMap<String, TableInfo.Column>(24);
        _columnsPlayerProfile.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("displayName", new TableInfo.Column("displayName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("gold", new TableInfo.Column("gold", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("totalSolved", new TableInfo.Column("totalSolved", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("commonSolved", new TableInfo.Column("commonSolved", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("rareSolved", new TableInfo.Column("rareSolved", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("epicSolved", new TableInfo.Column("epicSolved", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("legendarySolved", new TableInfo.Column("legendarySolved", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("commonSkipped", new TableInfo.Column("commonSkipped", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("rareSkipped", new TableInfo.Column("rareSkipped", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("epicSkipped", new TableInfo.Column("epicSkipped", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("legendarySkipped", new TableInfo.Column("legendarySkipped", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("fastestCommonMs", new TableInfo.Column("fastestCommonMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("fastestRareMs", new TableInfo.Column("fastestRareMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("fastestEpicMs", new TableInfo.Column("fastestEpicMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("fastestLegendaryMs", new TableInfo.Column("fastestLegendaryMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("totalGoldEarned", new TableInfo.Column("totalGoldEarned", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("skipTokens", new TableInfo.Column("skipTokens", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("lastSkipRegenTime", new TableInfo.Column("lastSkipRegenTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("unlockedTypes", new TableInfo.Column("unlockedTypes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("activeColorTheme", new TableInfo.Column("activeColorTheme", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("activeSkin", new TableInfo.Column("activeSkin", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("purchasedItems", new TableInfo.Column("purchasedItems", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPlayerProfile.put("activePuzzleType", new TableInfo.Column("activePuzzleType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPlayerProfile = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPlayerProfile = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPlayerProfile = new TableInfo("player_profile", _columnsPlayerProfile, _foreignKeysPlayerProfile, _indicesPlayerProfile);
        final TableInfo _existingPlayerProfile = TableInfo.read(db, "player_profile");
        if (!_infoPlayerProfile.equals(_existingPlayerProfile)) {
          return new RoomOpenHelper.ValidationResult(false, "player_profile(com.puzzlegrinder.data.db.PlayerProfileEntity).\n"
                  + " Expected:\n" + _infoPlayerProfile + "\n"
                  + " Found:\n" + _existingPlayerProfile);
        }
        final HashMap<String, TableInfo.Column> _columnsLeaderboardEntry = new HashMap<String, TableInfo.Column>(4);
        _columnsLeaderboardEntry.put("displayName", new TableInfo.Column("displayName", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLeaderboardEntry.put("totalSolved", new TableInfo.Column("totalSolved", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLeaderboardEntry.put("legendarySolved", new TableInfo.Column("legendarySolved", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLeaderboardEntry.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysLeaderboardEntry = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesLeaderboardEntry = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoLeaderboardEntry = new TableInfo("leaderboard_entry", _columnsLeaderboardEntry, _foreignKeysLeaderboardEntry, _indicesLeaderboardEntry);
        final TableInfo _existingLeaderboardEntry = TableInfo.read(db, "leaderboard_entry");
        if (!_infoLeaderboardEntry.equals(_existingLeaderboardEntry)) {
          return new RoomOpenHelper.ValidationResult(false, "leaderboard_entry(com.puzzlegrinder.data.db.LeaderboardEntity).\n"
                  + " Expected:\n" + _infoLeaderboardEntry + "\n"
                  + " Found:\n" + _existingLeaderboardEntry);
        }
        final HashMap<String, TableInfo.Column> _columnsCompletedPuzzles = new HashMap<String, TableInfo.Column>(7);
        _columnsCompletedPuzzles.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompletedPuzzles.put("seed", new TableInfo.Column("seed", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompletedPuzzles.put("rarity", new TableInfo.Column("rarity", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompletedPuzzles.put("puzzleType", new TableInfo.Column("puzzleType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompletedPuzzles.put("goldEarned", new TableInfo.Column("goldEarned", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompletedPuzzles.put("solveTimeMs", new TableInfo.Column("solveTimeMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCompletedPuzzles.put("completedAt", new TableInfo.Column("completedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCompletedPuzzles = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCompletedPuzzles = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCompletedPuzzles = new TableInfo("completed_puzzles", _columnsCompletedPuzzles, _foreignKeysCompletedPuzzles, _indicesCompletedPuzzles);
        final TableInfo _existingCompletedPuzzles = TableInfo.read(db, "completed_puzzles");
        if (!_infoCompletedPuzzles.equals(_existingCompletedPuzzles)) {
          return new RoomOpenHelper.ValidationResult(false, "completed_puzzles(com.puzzlegrinder.data.db.CompletedPuzzleEntity).\n"
                  + " Expected:\n" + _infoCompletedPuzzles + "\n"
                  + " Found:\n" + _existingCompletedPuzzles);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "2274bbb71950de1b7966438673bcd86b", "f8a591789ea07204fd4727b21c6a22f4");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "player_profile","leaderboard_entry","completed_puzzles");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `player_profile`");
      _db.execSQL("DELETE FROM `leaderboard_entry`");
      _db.execSQL("DELETE FROM `completed_puzzles`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(PlayerDao.class, PlayerDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(LeaderboardDao.class, LeaderboardDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CompletedPuzzleDao.class, CompletedPuzzleDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public PlayerDao playerDao() {
    if (_playerDao != null) {
      return _playerDao;
    } else {
      synchronized(this) {
        if(_playerDao == null) {
          _playerDao = new PlayerDao_Impl(this);
        }
        return _playerDao;
      }
    }
  }

  @Override
  public LeaderboardDao leaderboardDao() {
    if (_leaderboardDao != null) {
      return _leaderboardDao;
    } else {
      synchronized(this) {
        if(_leaderboardDao == null) {
          _leaderboardDao = new LeaderboardDao_Impl(this);
        }
        return _leaderboardDao;
      }
    }
  }

  @Override
  public CompletedPuzzleDao completedPuzzleDao() {
    if (_completedPuzzleDao != null) {
      return _completedPuzzleDao;
    } else {
      synchronized(this) {
        if(_completedPuzzleDao == null) {
          _completedPuzzleDao = new CompletedPuzzleDao_Impl(this);
        }
        return _completedPuzzleDao;
      }
    }
  }
}
