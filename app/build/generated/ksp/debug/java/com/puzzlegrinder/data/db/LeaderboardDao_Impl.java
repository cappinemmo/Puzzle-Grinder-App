package com.puzzlegrinder.data.db;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class LeaderboardDao_Impl implements LeaderboardDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<LeaderboardEntity> __insertionAdapterOfLeaderboardEntity;

  public LeaderboardDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfLeaderboardEntity = new EntityInsertionAdapter<LeaderboardEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `leaderboard_entry` (`displayName`,`totalSolved`,`legendarySolved`,`timestamp`) VALUES (?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LeaderboardEntity entity) {
        statement.bindString(1, entity.getDisplayName());
        statement.bindLong(2, entity.getTotalSolved());
        statement.bindLong(3, entity.getLegendarySolved());
        statement.bindLong(4, entity.getTimestamp());
      }
    };
  }

  @Override
  public Object upsert(final LeaderboardEntity entry,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfLeaderboardEntity.insert(entry);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public LiveData<List<LeaderboardEntity>> getTopPlayers() {
    final String _sql = "SELECT * FROM leaderboard_entry ORDER BY totalSolved DESC LIMIT 100";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"leaderboard_entry"}, false, new Callable<List<LeaderboardEntity>>() {
      @Override
      @Nullable
      public List<LeaderboardEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDisplayName = CursorUtil.getColumnIndexOrThrow(_cursor, "displayName");
          final int _cursorIndexOfTotalSolved = CursorUtil.getColumnIndexOrThrow(_cursor, "totalSolved");
          final int _cursorIndexOfLegendarySolved = CursorUtil.getColumnIndexOrThrow(_cursor, "legendarySolved");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final List<LeaderboardEntity> _result = new ArrayList<LeaderboardEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LeaderboardEntity _item;
            final String _tmpDisplayName;
            _tmpDisplayName = _cursor.getString(_cursorIndexOfDisplayName);
            final int _tmpTotalSolved;
            _tmpTotalSolved = _cursor.getInt(_cursorIndexOfTotalSolved);
            final int _tmpLegendarySolved;
            _tmpLegendarySolved = _cursor.getInt(_cursorIndexOfLegendarySolved);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            _item = new LeaderboardEntity(_tmpDisplayName,_tmpTotalSolved,_tmpLegendarySolved,_tmpTimestamp);
            _result.add(_item);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
