package com.ipn.upiicsa.moneytrack.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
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
public final class MovimientoDao_Impl implements MovimientoDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<MovimientoEntity> __insertionAdapterOfMovimientoEntity;

  private final EntityDeletionOrUpdateAdapter<MovimientoEntity> __deletionAdapterOfMovimientoEntity;

  private final SharedSQLiteStatement __preparedStmtOfMarcarComoSincronizado;

  public MovimientoDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMovimientoEntity = new EntityInsertionAdapter<MovimientoEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `movimientos` (`id`,`titulo`,`monto`,`tipo`,`categoria`,`fecha`,`rutaFotoLocal`,`urlFotoNube`,`sincronizado`) VALUES (?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MovimientoEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getTitulo());
        statement.bindDouble(3, entity.getMonto());
        statement.bindString(4, entity.getTipo());
        statement.bindString(5, entity.getCategoria());
        statement.bindLong(6, entity.getFecha());
        if (entity.getRutaFotoLocal() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getRutaFotoLocal());
        }
        if (entity.getUrlFotoNube() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getUrlFotoNube());
        }
        final int _tmp = entity.getSincronizado() ? 1 : 0;
        statement.bindLong(9, _tmp);
      }
    };
    this.__deletionAdapterOfMovimientoEntity = new EntityDeletionOrUpdateAdapter<MovimientoEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `movimientos` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MovimientoEntity entity) {
        statement.bindString(1, entity.getId());
      }
    };
    this.__preparedStmtOfMarcarComoSincronizado = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE movimientos SET sincronizado = 1, urlFotoNube = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertar(final MovimientoEntity movimiento,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfMovimientoEntity.insert(movimiento);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object eliminar(final MovimientoEntity movimiento,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfMovimientoEntity.handle(movimiento);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object marcarComoSincronizado(final String id, final String urlNube,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarcarComoSincronizado.acquire();
        int _argIndex = 1;
        if (urlNube == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, urlNube);
        }
        _argIndex = 2;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfMarcarComoSincronizado.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<MovimientoEntity>> obtenerTodos() {
    final String _sql = "SELECT * FROM movimientos ORDER BY fecha DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"movimientos"}, new Callable<List<MovimientoEntity>>() {
      @Override
      @NonNull
      public List<MovimientoEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitulo = CursorUtil.getColumnIndexOrThrow(_cursor, "titulo");
          final int _cursorIndexOfMonto = CursorUtil.getColumnIndexOrThrow(_cursor, "monto");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final int _cursorIndexOfCategoria = CursorUtil.getColumnIndexOrThrow(_cursor, "categoria");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfRutaFotoLocal = CursorUtil.getColumnIndexOrThrow(_cursor, "rutaFotoLocal");
          final int _cursorIndexOfUrlFotoNube = CursorUtil.getColumnIndexOrThrow(_cursor, "urlFotoNube");
          final int _cursorIndexOfSincronizado = CursorUtil.getColumnIndexOrThrow(_cursor, "sincronizado");
          final List<MovimientoEntity> _result = new ArrayList<MovimientoEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MovimientoEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitulo;
            _tmpTitulo = _cursor.getString(_cursorIndexOfTitulo);
            final double _tmpMonto;
            _tmpMonto = _cursor.getDouble(_cursorIndexOfMonto);
            final String _tmpTipo;
            _tmpTipo = _cursor.getString(_cursorIndexOfTipo);
            final String _tmpCategoria;
            _tmpCategoria = _cursor.getString(_cursorIndexOfCategoria);
            final long _tmpFecha;
            _tmpFecha = _cursor.getLong(_cursorIndexOfFecha);
            final String _tmpRutaFotoLocal;
            if (_cursor.isNull(_cursorIndexOfRutaFotoLocal)) {
              _tmpRutaFotoLocal = null;
            } else {
              _tmpRutaFotoLocal = _cursor.getString(_cursorIndexOfRutaFotoLocal);
            }
            final String _tmpUrlFotoNube;
            if (_cursor.isNull(_cursorIndexOfUrlFotoNube)) {
              _tmpUrlFotoNube = null;
            } else {
              _tmpUrlFotoNube = _cursor.getString(_cursorIndexOfUrlFotoNube);
            }
            final boolean _tmpSincronizado;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfSincronizado);
            _tmpSincronizado = _tmp != 0;
            _item = new MovimientoEntity(_tmpId,_tmpTitulo,_tmpMonto,_tmpTipo,_tmpCategoria,_tmpFecha,_tmpRutaFotoLocal,_tmpUrlFotoNube,_tmpSincronizado);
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
  public Object obtenerNoSincronizados(
      final Continuation<? super List<MovimientoEntity>> $completion) {
    final String _sql = "SELECT * FROM movimientos WHERE sincronizado = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<MovimientoEntity>>() {
      @Override
      @NonNull
      public List<MovimientoEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitulo = CursorUtil.getColumnIndexOrThrow(_cursor, "titulo");
          final int _cursorIndexOfMonto = CursorUtil.getColumnIndexOrThrow(_cursor, "monto");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final int _cursorIndexOfCategoria = CursorUtil.getColumnIndexOrThrow(_cursor, "categoria");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfRutaFotoLocal = CursorUtil.getColumnIndexOrThrow(_cursor, "rutaFotoLocal");
          final int _cursorIndexOfUrlFotoNube = CursorUtil.getColumnIndexOrThrow(_cursor, "urlFotoNube");
          final int _cursorIndexOfSincronizado = CursorUtil.getColumnIndexOrThrow(_cursor, "sincronizado");
          final List<MovimientoEntity> _result = new ArrayList<MovimientoEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MovimientoEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitulo;
            _tmpTitulo = _cursor.getString(_cursorIndexOfTitulo);
            final double _tmpMonto;
            _tmpMonto = _cursor.getDouble(_cursorIndexOfMonto);
            final String _tmpTipo;
            _tmpTipo = _cursor.getString(_cursorIndexOfTipo);
            final String _tmpCategoria;
            _tmpCategoria = _cursor.getString(_cursorIndexOfCategoria);
            final long _tmpFecha;
            _tmpFecha = _cursor.getLong(_cursorIndexOfFecha);
            final String _tmpRutaFotoLocal;
            if (_cursor.isNull(_cursorIndexOfRutaFotoLocal)) {
              _tmpRutaFotoLocal = null;
            } else {
              _tmpRutaFotoLocal = _cursor.getString(_cursorIndexOfRutaFotoLocal);
            }
            final String _tmpUrlFotoNube;
            if (_cursor.isNull(_cursorIndexOfUrlFotoNube)) {
              _tmpUrlFotoNube = null;
            } else {
              _tmpUrlFotoNube = _cursor.getString(_cursorIndexOfUrlFotoNube);
            }
            final boolean _tmpSincronizado;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfSincronizado);
            _tmpSincronizado = _tmp != 0;
            _item = new MovimientoEntity(_tmpId,_tmpTitulo,_tmpMonto,_tmpTipo,_tmpCategoria,_tmpFecha,_tmpRutaFotoLocal,_tmpUrlFotoNube,_tmpSincronizado);
            _result.add(_item);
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
