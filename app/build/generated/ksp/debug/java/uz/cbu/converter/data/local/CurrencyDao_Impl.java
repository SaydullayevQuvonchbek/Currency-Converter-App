package uz.cbu.converter.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CurrencyDao_Impl implements CurrencyDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CurrencyEntity> __insertionAdapterOfCurrencyEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public CurrencyDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCurrencyEntity = new EntityInsertionAdapter<CurrencyEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `currencies` (`id`,`Code`,`Ccy`,`CcyNm_RU`,`CcyNm_UZ`,`CcyNm_UZC`,`CcyNm_EN`,`Nominal`,`Rate`,`Diff`,`Date`) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CurrencyEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getCode());
        statement.bindString(3, entity.getCcy());
        statement.bindString(4, entity.getCcyNmRu());
        statement.bindString(5, entity.getCcyNmUz());
        statement.bindString(6, entity.getCcyNmUzc());
        statement.bindString(7, entity.getCcyNmEn());
        statement.bindString(8, entity.getNominal());
        statement.bindString(9, entity.getRate());
        statement.bindString(10, entity.getDiff());
        statement.bindString(11, entity.getDate());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM currencies";
        return _query;
      }
    };
  }

  @Override
  public Object insertAll(final List<CurrencyEntity> currencies,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCurrencyEntity.insert(currencies);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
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
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<CurrencyEntity>> getAllCurrencies() {
    final String _sql = "SELECT * FROM currencies ORDER BY id";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"currencies"}, new Callable<List<CurrencyEntity>>() {
      @Override
      @NonNull
      public List<CurrencyEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "Code");
          final int _cursorIndexOfCcy = CursorUtil.getColumnIndexOrThrow(_cursor, "Ccy");
          final int _cursorIndexOfCcyNmRu = CursorUtil.getColumnIndexOrThrow(_cursor, "CcyNm_RU");
          final int _cursorIndexOfCcyNmUz = CursorUtil.getColumnIndexOrThrow(_cursor, "CcyNm_UZ");
          final int _cursorIndexOfCcyNmUzc = CursorUtil.getColumnIndexOrThrow(_cursor, "CcyNm_UZC");
          final int _cursorIndexOfCcyNmEn = CursorUtil.getColumnIndexOrThrow(_cursor, "CcyNm_EN");
          final int _cursorIndexOfNominal = CursorUtil.getColumnIndexOrThrow(_cursor, "Nominal");
          final int _cursorIndexOfRate = CursorUtil.getColumnIndexOrThrow(_cursor, "Rate");
          final int _cursorIndexOfDiff = CursorUtil.getColumnIndexOrThrow(_cursor, "Diff");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "Date");
          final List<CurrencyEntity> _result = new ArrayList<CurrencyEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CurrencyEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final String _tmpCcy;
            _tmpCcy = _cursor.getString(_cursorIndexOfCcy);
            final String _tmpCcyNmRu;
            _tmpCcyNmRu = _cursor.getString(_cursorIndexOfCcyNmRu);
            final String _tmpCcyNmUz;
            _tmpCcyNmUz = _cursor.getString(_cursorIndexOfCcyNmUz);
            final String _tmpCcyNmUzc;
            _tmpCcyNmUzc = _cursor.getString(_cursorIndexOfCcyNmUzc);
            final String _tmpCcyNmEn;
            _tmpCcyNmEn = _cursor.getString(_cursorIndexOfCcyNmEn);
            final String _tmpNominal;
            _tmpNominal = _cursor.getString(_cursorIndexOfNominal);
            final String _tmpRate;
            _tmpRate = _cursor.getString(_cursorIndexOfRate);
            final String _tmpDiff;
            _tmpDiff = _cursor.getString(_cursorIndexOfDiff);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            _item = new CurrencyEntity(_tmpId,_tmpCode,_tmpCcy,_tmpCcyNmRu,_tmpCcyNmUz,_tmpCcyNmUzc,_tmpCcyNmEn,_tmpNominal,_tmpRate,_tmpDiff,_tmpDate);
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

  @Override
  public Object getCurrencyByCode(final String code,
      final Continuation<? super CurrencyEntity> $completion) {
    final String _sql = "SELECT * FROM currencies WHERE Ccy = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, code);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CurrencyEntity>() {
      @Override
      @Nullable
      public CurrencyEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCode = CursorUtil.getColumnIndexOrThrow(_cursor, "Code");
          final int _cursorIndexOfCcy = CursorUtil.getColumnIndexOrThrow(_cursor, "Ccy");
          final int _cursorIndexOfCcyNmRu = CursorUtil.getColumnIndexOrThrow(_cursor, "CcyNm_RU");
          final int _cursorIndexOfCcyNmUz = CursorUtil.getColumnIndexOrThrow(_cursor, "CcyNm_UZ");
          final int _cursorIndexOfCcyNmUzc = CursorUtil.getColumnIndexOrThrow(_cursor, "CcyNm_UZC");
          final int _cursorIndexOfCcyNmEn = CursorUtil.getColumnIndexOrThrow(_cursor, "CcyNm_EN");
          final int _cursorIndexOfNominal = CursorUtil.getColumnIndexOrThrow(_cursor, "Nominal");
          final int _cursorIndexOfRate = CursorUtil.getColumnIndexOrThrow(_cursor, "Rate");
          final int _cursorIndexOfDiff = CursorUtil.getColumnIndexOrThrow(_cursor, "Diff");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "Date");
          final CurrencyEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpCode;
            _tmpCode = _cursor.getString(_cursorIndexOfCode);
            final String _tmpCcy;
            _tmpCcy = _cursor.getString(_cursorIndexOfCcy);
            final String _tmpCcyNmRu;
            _tmpCcyNmRu = _cursor.getString(_cursorIndexOfCcyNmRu);
            final String _tmpCcyNmUz;
            _tmpCcyNmUz = _cursor.getString(_cursorIndexOfCcyNmUz);
            final String _tmpCcyNmUzc;
            _tmpCcyNmUzc = _cursor.getString(_cursorIndexOfCcyNmUzc);
            final String _tmpCcyNmEn;
            _tmpCcyNmEn = _cursor.getString(_cursorIndexOfCcyNmEn);
            final String _tmpNominal;
            _tmpNominal = _cursor.getString(_cursorIndexOfNominal);
            final String _tmpRate;
            _tmpRate = _cursor.getString(_cursorIndexOfRate);
            final String _tmpDiff;
            _tmpDiff = _cursor.getString(_cursorIndexOfDiff);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            _result = new CurrencyEntity(_tmpId,_tmpCode,_tmpCcy,_tmpCcyNmRu,_tmpCcyNmUz,_tmpCcyNmUzc,_tmpCcyNmEn,_tmpNominal,_tmpRate,_tmpDiff,_tmpDate);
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
