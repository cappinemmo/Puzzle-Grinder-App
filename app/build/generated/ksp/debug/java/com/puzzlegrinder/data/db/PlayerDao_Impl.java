package com.puzzlegrinder.data.db;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class PlayerDao_Impl implements PlayerDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PlayerProfileEntity> __insertionAdapterOfPlayerProfileEntity;

  private final SharedSQLiteStatement __preparedStmtOfAddGold;

  private final SharedSQLiteStatement __preparedStmtOfSpendGold;

  private final SharedSQLiteStatement __preparedStmtOfIncrementSolved;

  private final SharedSQLiteStatement __preparedStmtOfIncrementSkipped;

  private final SharedSQLiteStatement __preparedStmtOfUpdateFastestCommon;

  private final SharedSQLiteStatement __preparedStmtOfUpdateFastestRare;

  private final SharedSQLiteStatement __preparedStmtOfUpdateFastestEpic;

  private final SharedSQLiteStatement __preparedStmtOfUpdateFastestLegendary;

  private final SharedSQLiteStatement __preparedStmtOfUpdateSkips;

  private final SharedSQLiteStatement __preparedStmtOfUpdateUnlockedTypes;

  private final SharedSQLiteStatement __preparedStmtOfSetColorTheme;

  private final SharedSQLiteStatement __preparedStmtOfSetSkin;

  private final SharedSQLiteStatement __preparedStmtOfUpdatePurchasedItems;

  private final SharedSQLiteStatement __preparedStmtOfSetActivePuzzleType;

  public PlayerDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPlayerProfileEntity = new EntityInsertionAdapter<PlayerProfileEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `player_profile` (`id`,`displayName`,`gold`,`totalSolved`,`commonSolved`,`rareSolved`,`epicSolved`,`legendarySolved`,`commonSkipped`,`rareSkipped`,`epicSkipped`,`legendarySkipped`,`fastestCommonMs`,`fastestRareMs`,`fastestEpicMs`,`fastestLegendaryMs`,`totalGoldEarned`,`skipTokens`,`lastSkipRegenTime`,`unlockedTypes`,`activeColorTheme`,`activeSkin`,`purchasedItems`,`activePuzzleType`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PlayerProfileEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getDisplayName());
        statement.bindLong(3, entity.getGold());
        statement.bindLong(4, entity.getTotalSolved());
        statement.bindLong(5, entity.getCommonSolved());
        statement.bindLong(6, entity.getRareSolved());
        statement.bindLong(7, entity.getEpicSolved());
        statement.bindLong(8, entity.getLegendarySolved());
        statement.bindLong(9, entity.getCommonSkipped());
        statement.bindLong(10, entity.getRareSkipped());
        statement.bindLong(11, entity.getEpicSkipped());
        statement.bindLong(12, entity.getLegendarySkipped());
        statement.bindLong(13, entity.getFastestCommonMs());
        statement.bindLong(14, entity.getFastestRareMs());
        statement.bindLong(15, entity.getFastestEpicMs());
        statement.bindLong(16, entity.getFastestLegendaryMs());
        statement.bindLong(17, entity.getTotalGoldEarned());
        statement.bindLong(18, entity.getSkipTokens());
        statement.bindLong(19, entity.getLastSkipRegenTime());
        statement.bindString(20, entity.getUnlockedTypes());
        statement.bindString(21, entity.getActiveColorTheme());
        statement.bindString(22, entity.getActiveSkin());
        statement.bindString(23, entity.getPurchasedItems());
        statement.bindString(24, entity.getActivePuzzleType());
      }
    };
    this.__preparedStmtOfAddGold = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE player_profile SET gold = gold + ? WHERE id = 1";
        return _query;
      }
    };
    this.__preparedStmtOfSpendGold = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE player_profile SET gold = gold - ? WHERE id = 1";
        return _query;
      }
    };
    this.__preparedStmtOfIncrementSolved = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        UPDATE player_profile \n"
                + "        SET totalSolved = totalSolved + 1,\n"
                + "            commonSolved = commonSolved + ?,\n"
                + "            rareSolved = rareSolved + ?,\n"
                + "            epicSolved = epicSolved + ?,\n"
                + "            legendarySolved = legendarySolved + ?,\n"
                + "            totalGoldEarned = totalGoldEarned + ?\n"
                + "        WHERE id = 1\n"
                + "    ";
        return _query;
      }
    };
    this.__preparedStmtOfIncrementSkipped = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        UPDATE player_profile\n"
                + "        SET commonSkipped = commonSkipped + ?,\n"
                + "            rareSkipped = rareSkipped + ?,\n"
                + "            epicSkipped = epicSkipped + ?,\n"
                + "            legendarySkipped = legendarySkipped + ?\n"
                + "        WHERE id = 1\n"
                + "    ";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateFastestCommon = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        UPDATE player_profile\n"
                + "        SET fastestCommonMs = CASE WHEN ? < fastestCommonMs THEN ? ELSE fastestCommonMs END\n"
                + "        WHERE id = 1 AND ? = 1\n"
                + "    ";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateFastestRare = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        UPDATE player_profile\n"
                + "        SET fastestRareMs = CASE WHEN ? < fastestRareMs THEN ? ELSE fastestRareMs END\n"
                + "        WHERE id = 1 AND ? = 1\n"
                + "    ";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateFastestEpic = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        UPDATE player_profile\n"
                + "        SET fastestEpicMs = CASE WHEN ? < fastestEpicMs THEN ? ELSE fastestEpicMs END\n"
                + "        WHERE id = 1 AND ? = 1\n"
                + "    ";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateFastestLegendary = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        UPDATE player_profile\n"
                + "        SET fastestLegendaryMs = CASE WHEN ? < fastestLegendaryMs THEN ? ELSE fastestLegendaryMs END\n"
                + "        WHERE id = 1 AND ? = 1\n"
                + "    ";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateSkips = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE player_profile SET skipTokens = ?, lastSkipRegenTime = ? WHERE id = 1";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateUnlockedTypes = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE player_profile SET unlockedTypes = ? WHERE id = 1";
        return _query;
      }
    };
    this.__preparedStmtOfSetColorTheme = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE player_profile SET activeColorTheme = ? WHERE id = 1";
        return _query;
      }
    };
    this.__preparedStmtOfSetSkin = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE player_profile SET activeSkin = ? WHERE id = 1";
        return _query;
      }
    };
    this.__preparedStmtOfUpdatePurchasedItems = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE player_profile SET purchasedItems = ? WHERE id = 1";
        return _query;
      }
    };
    this.__preparedStmtOfSetActivePuzzleType = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE player_profile SET activePuzzleType = ? WHERE id = 1";
        return _query;
      }
    };
  }

  @Override
  public Object upsertProfile(final PlayerProfileEntity profile,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfPlayerProfileEntity.insert(profile);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object addGold(final int amount, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfAddGold.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, amount);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfAddGold.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object spendGold(final int amount, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSpendGold.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, amount);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfSpendGold.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object incrementSolved(final int c, final int r, final int e, final int l, final int gold,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfIncrementSolved.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, c);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, r);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, e);
        _argIndex = 4;
        _stmt.bindLong(_argIndex, l);
        _argIndex = 5;
        _stmt.bindLong(_argIndex, gold);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfIncrementSolved.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object incrementSkipped(final int c, final int r, final int e, final int l,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfIncrementSkipped.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, c);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, r);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, e);
        _argIndex = 4;
        _stmt.bindLong(_argIndex, l);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfIncrementSkipped.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateFastestCommon(final long ms, final int isCommon,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateFastestCommon.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, ms);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, ms);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, isCommon);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateFastestCommon.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateFastestRare(final long ms, final int isRare,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateFastestRare.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, ms);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, ms);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, isRare);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateFastestRare.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateFastestEpic(final long ms, final int isEpic,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateFastestEpic.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, ms);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, ms);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, isEpic);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateFastestEpic.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateFastestLegendary(final long ms, final int isLegendary,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateFastestLegendary.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, ms);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, ms);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, isLegendary);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateFastestLegendary.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSkips(final int tokens, final long time,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateSkips.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, tokens);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, time);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateSkips.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateUnlockedTypes(final String types,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateUnlockedTypes.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, types);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateUnlockedTypes.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setColorTheme(final String theme, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetColorTheme.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, theme);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfSetColorTheme.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setSkin(final String skin, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetSkin.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, skin);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfSetSkin.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updatePurchasedItems(final String items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdatePurchasedItems.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, items);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdatePurchasedItems.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setActivePuzzleType(final String type,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetActivePuzzleType.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, type);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfSetActivePuzzleType.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public LiveData<PlayerProfileEntity> getProfile() {
    final String _sql = "SELECT * FROM player_profile WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"player_profile"}, false, new Callable<PlayerProfileEntity>() {
      @Override
      @Nullable
      public PlayerProfileEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDisplayName = CursorUtil.getColumnIndexOrThrow(_cursor, "displayName");
          final int _cursorIndexOfGold = CursorUtil.getColumnIndexOrThrow(_cursor, "gold");
          final int _cursorIndexOfTotalSolved = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSolved");
          final int _cursorIndexOfCommonSolved = CursorUtil.getColumnIndexOrThrow(_cursor, "commonSolved");
          final int _cursorIndexOfRareSolved = CursorUtil.getColumnIndexOrThrow(_cursor, "rareSolved");
          final int _cursorIndexOfEpicSolved = CursorUtil.getColumnIndexOrThrow(_cursor, "epicSolved");
          final int _cursorIndexOfLegendarySolved = CursorUtil.getColumnIndexOrThrow(_cursor, "legendarySolved");
          final int _cursorIndexOfCommonSkipped = CursorUtil.getColumnIndexOrThrow(_cursor, "commonSkipped");
          final int _cursorIndexOfRareSkipped = CursorUtil.getColumnIndexOrThrow(_cursor, "rareSkipped");
          final int _cursorIndexOfEpicSkipped = CursorUtil.getColumnIndexOrThrow(_cursor, "epicSkipped");
          final int _cursorIndexOfLegendarySkipped = CursorUtil.getColumnIndexOrThrow(_cursor, "legendarySkipped");
          final int _cursorIndexOfFastestCommonMs = CursorUtil.getColumnIndexOrThrow(_cursor, "fastestCommonMs");
          final int _cursorIndexOfFastestRareMs = CursorUtil.getColumnIndexOrThrow(_cursor, "fastestRareMs");
          final int _cursorIndexOfFastestEpicMs = CursorUtil.getColumnIndexOrThrow(_cursor, "fastestEpicMs");
          final int _cursorIndexOfFastestLegendaryMs = CursorUtil.getColumnIndexOrThrow(_cursor, "fastestLegendaryMs");
          final int _cursorIndexOfTotalGoldEarned = CursorUtil.getColumnIndexOrThrow(_cursor, "totalGoldEarned");
          final int _cursorIndexOfSkipTokens = CursorUtil.getColumnIndexOrThrow(_cursor, "skipTokens");
          final int _cursorIndexOfLastSkipRegenTime = CursorUtil.getColumnIndexOrThrow(_cursor, "lastSkipRegenTime");
          final int _cursorIndexOfUnlockedTypes = CursorUtil.getColumnIndexOrThrow(_cursor, "unlockedTypes");
          final int _cursorIndexOfActiveColorTheme = CursorUtil.getColumnIndexOrThrow(_cursor, "activeColorTheme");
          final int _cursorIndexOfActiveSkin = CursorUtil.getColumnIndexOrThrow(_cursor, "activeSkin");
          final int _cursorIndexOfPurchasedItems = CursorUtil.getColumnIndexOrThrow(_cursor, "purchasedItems");
          final int _cursorIndexOfActivePuzzleType = CursorUtil.getColumnIndexOrThrow(_cursor, "activePuzzleType");
          final PlayerProfileEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpDisplayName;
            _tmpDisplayName = _cursor.getString(_cursorIndexOfDisplayName);
            final int _tmpGold;
            _tmpGold = _cursor.getInt(_cursorIndexOfGold);
            final int _tmpTotalSolved;
            _tmpTotalSolved = _cursor.getInt(_cursorIndexOfTotalSolved);
            final int _tmpCommonSolved;
            _tmpCommonSolved = _cursor.getInt(_cursorIndexOfCommonSolved);
            final int _tmpRareSolved;
            _tmpRareSolved = _cursor.getInt(_cursorIndexOfRareSolved);
            final int _tmpEpicSolved;
            _tmpEpicSolved = _cursor.getInt(_cursorIndexOfEpicSolved);
            final int _tmpLegendarySolved;
            _tmpLegendarySolved = _cursor.getInt(_cursorIndexOfLegendarySolved);
            final int _tmpCommonSkipped;
            _tmpCommonSkipped = _cursor.getInt(_cursorIndexOfCommonSkipped);
            final int _tmpRareSkipped;
            _tmpRareSkipped = _cursor.getInt(_cursorIndexOfRareSkipped);
            final int _tmpEpicSkipped;
            _tmpEpicSkipped = _cursor.getInt(_cursorIndexOfEpicSkipped);
            final int _tmpLegendarySkipped;
            _tmpLegendarySkipped = _cursor.getInt(_cursorIndexOfLegendarySkipped);
            final long _tmpFastestCommonMs;
            _tmpFastestCommonMs = _cursor.getLong(_cursorIndexOfFastestCommonMs);
            final long _tmpFastestRareMs;
            _tmpFastestRareMs = _cursor.getLong(_cursorIndexOfFastestRareMs);
            final long _tmpFastestEpicMs;
            _tmpFastestEpicMs = _cursor.getLong(_cursorIndexOfFastestEpicMs);
            final long _tmpFastestLegendaryMs;
            _tmpFastestLegendaryMs = _cursor.getLong(_cursorIndexOfFastestLegendaryMs);
            final int _tmpTotalGoldEarned;
            _tmpTotalGoldEarned = _cursor.getInt(_cursorIndexOfTotalGoldEarned);
            final int _tmpSkipTokens;
            _tmpSkipTokens = _cursor.getInt(_cursorIndexOfSkipTokens);
            final long _tmpLastSkipRegenTime;
            _tmpLastSkipRegenTime = _cursor.getLong(_cursorIndexOfLastSkipRegenTime);
            final String _tmpUnlockedTypes;
            _tmpUnlockedTypes = _cursor.getString(_cursorIndexOfUnlockedTypes);
            final String _tmpActiveColorTheme;
            _tmpActiveColorTheme = _cursor.getString(_cursorIndexOfActiveColorTheme);
            final String _tmpActiveSkin;
            _tmpActiveSkin = _cursor.getString(_cursorIndexOfActiveSkin);
            final String _tmpPurchasedItems;
            _tmpPurchasedItems = _cursor.getString(_cursorIndexOfPurchasedItems);
            final String _tmpActivePuzzleType;
            _tmpActivePuzzleType = _cursor.getString(_cursorIndexOfActivePuzzleType);
            _result = new PlayerProfileEntity(_tmpId,_tmpDisplayName,_tmpGold,_tmpTotalSolved,_tmpCommonSolved,_tmpRareSolved,_tmpEpicSolved,_tmpLegendarySolved,_tmpCommonSkipped,_tmpRareSkipped,_tmpEpicSkipped,_tmpLegendarySkipped,_tmpFastestCommonMs,_tmpFastestRareMs,_tmpFastestEpicMs,_tmpFastestLegendaryMs,_tmpTotalGoldEarned,_tmpSkipTokens,_tmpLastSkipRegenTime,_tmpUnlockedTypes,_tmpActiveColorTheme,_tmpActiveSkin,_tmpPurchasedItems,_tmpActivePuzzleType);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getProfileOnce(final Continuation<? super PlayerProfileEntity> $completion) {
    final String _sql = "SELECT * FROM player_profile WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<PlayerProfileEntity>() {
      @Override
      @Nullable
      public PlayerProfileEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDisplayName = CursorUtil.getColumnIndexOrThrow(_cursor, "displayName");
          final int _cursorIndexOfGold = CursorUtil.getColumnIndexOrThrow(_cursor, "gold");
          final int _cursorIndexOfTotalSolved = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSolved");
          final int _cursorIndexOfCommonSolved = CursorUtil.getColumnIndexOrThrow(_cursor, "commonSolved");
          final int _cursorIndexOfRareSolved = CursorUtil.getColumnIndexOrThrow(_cursor, "rareSolved");
          final int _cursorIndexOfEpicSolved = CursorUtil.getColumnIndexOrThrow(_cursor, "epicSolved");
          final int _cursorIndexOfLegendarySolved = CursorUtil.getColumnIndexOrThrow(_cursor, "legendarySolved");
          final int _cursorIndexOfCommonSkipped = CursorUtil.getColumnIndexOrThrow(_cursor, "commonSkipped");
          final int _cursorIndexOfRareSkipped = CursorUtil.getColumnIndexOrThrow(_cursor, "rareSkipped");
          final int _cursorIndexOfEpicSkipped = CursorUtil.getColumnIndexOrThrow(_cursor, "epicSkipped");
          final int _cursorIndexOfLegendarySkipped = CursorUtil.getColumnIndexOrThrow(_cursor, "legendarySkipped");
          final int _cursorIndexOfFastestCommonMs = CursorUtil.getColumnIndexOrThrow(_cursor, "fastestCommonMs");
          final int _cursorIndexOfFastestRareMs = CursorUtil.getColumnIndexOrThrow(_cursor, "fastestRareMs");
          final int _cursorIndexOfFastestEpicMs = CursorUtil.getColumnIndexOrThrow(_cursor, "fastestEpicMs");
          final int _cursorIndexOfFastestLegendaryMs = CursorUtil.getColumnIndexOrThrow(_cursor, "fastestLegendaryMs");
          final int _cursorIndexOfTotalGoldEarned = CursorUtil.getColumnIndexOrThrow(_cursor, "totalGoldEarned");
          final int _cursorIndexOfSkipTokens = CursorUtil.getColumnIndexOrThrow(_cursor, "skipTokens");
          final int _cursorIndexOfLastSkipRegenTime = CursorUtil.getColumnIndexOrThrow(_cursor, "lastSkipRegenTime");
          final int _cursorIndexOfUnlockedTypes = CursorUtil.getColumnIndexOrThrow(_cursor, "unlockedTypes");
          final int _cursorIndexOfActiveColorTheme = CursorUtil.getColumnIndexOrThrow(_cursor, "activeColorTheme");
          final int _cursorIndexOfActiveSkin = CursorUtil.getColumnIndexOrThrow(_cursor, "activeSkin");
          final int _cursorIndexOfPurchasedItems = CursorUtil.getColumnIndexOrThrow(_cursor, "purchasedItems");
          final int _cursorIndexOfActivePuzzleType = CursorUtil.getColumnIndexOrThrow(_cursor, "activePuzzleType");
          final PlayerProfileEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpDisplayName;
            _tmpDisplayName = _cursor.getString(_cursorIndexOfDisplayName);
            final int _tmpGold;
            _tmpGold = _cursor.getInt(_cursorIndexOfGold);
            final int _tmpTotalSolved;
            _tmpTotalSolved = _cursor.getInt(_cursorIndexOfTotalSolved);
            final int _tmpCommonSolved;
            _tmpCommonSolved = _cursor.getInt(_cursorIndexOfCommonSolved);
            final int _tmpRareSolved;
            _tmpRareSolved = _cursor.getInt(_cursorIndexOfRareSolved);
            final int _tmpEpicSolved;
            _tmpEpicSolved = _cursor.getInt(_cursorIndexOfEpicSolved);
            final int _tmpLegendarySolved;
            _tmpLegendarySolved = _cursor.getInt(_cursorIndexOfLegendarySolved);
            final int _tmpCommonSkipped;
            _tmpCommonSkipped = _cursor.getInt(_cursorIndexOfCommonSkipped);
            final int _tmpRareSkipped;
            _tmpRareSkipped = _cursor.getInt(_cursorIndexOfRareSkipped);
            final int _tmpEpicSkipped;
            _tmpEpicSkipped = _cursor.getInt(_cursorIndexOfEpicSkipped);
            final int _tmpLegendarySkipped;
            _tmpLegendarySkipped = _cursor.getInt(_cursorIndexOfLegendarySkipped);
            final long _tmpFastestCommonMs;
            _tmpFastestCommonMs = _cursor.getLong(_cursorIndexOfFastestCommonMs);
            final long _tmpFastestRareMs;
            _tmpFastestRareMs = _cursor.getLong(_cursorIndexOfFastestRareMs);
            final long _tmpFastestEpicMs;
            _tmpFastestEpicMs = _cursor.getLong(_cursorIndexOfFastestEpicMs);
            final long _tmpFastestLegendaryMs;
            _tmpFastestLegendaryMs = _cursor.getLong(_cursorIndexOfFastestLegendaryMs);
            final int _tmpTotalGoldEarned;
            _tmpTotalGoldEarned = _cursor.getInt(_cursorIndexOfTotalGoldEarned);
            final int _tmpSkipTokens;
            _tmpSkipTokens = _cursor.getInt(_cursorIndexOfSkipTokens);
            final long _tmpLastSkipRegenTime;
            _tmpLastSkipRegenTime = _cursor.getLong(_cursorIndexOfLastSkipRegenTime);
            final String _tmpUnlockedTypes;
            _tmpUnlockedTypes = _cursor.getString(_cursorIndexOfUnlockedTypes);
            final String _tmpActiveColorTheme;
            _tmpActiveColorTheme = _cursor.getString(_cursorIndexOfActiveColorTheme);
            final String _tmpActiveSkin;
            _tmpActiveSkin = _cursor.getString(_cursorIndexOfActiveSkin);
            final String _tmpPurchasedItems;
            _tmpPurchasedItems = _cursor.getString(_cursorIndexOfPurchasedItems);
            final String _tmpActivePuzzleType;
            _tmpActivePuzzleType = _cursor.getString(_cursorIndexOfActivePuzzleType);
            _result = new PlayerProfileEntity(_tmpId,_tmpDisplayName,_tmpGold,_tmpTotalSolved,_tmpCommonSolved,_tmpRareSolved,_tmpEpicSolved,_tmpLegendarySolved,_tmpCommonSkipped,_tmpRareSkipped,_tmpEpicSkipped,_tmpLegendarySkipped,_tmpFastestCommonMs,_tmpFastestRareMs,_tmpFastestEpicMs,_tmpFastestLegendaryMs,_tmpTotalGoldEarned,_tmpSkipTokens,_tmpLastSkipRegenTime,_tmpUnlockedTypes,_tmpActiveColorTheme,_tmpActiveSkin,_tmpPurchasedItems,_tmpActivePuzzleType);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
