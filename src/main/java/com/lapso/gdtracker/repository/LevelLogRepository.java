package com.lapso.gdtracker.repository;

import com.lapso.gdtracker.model.GameList;
import com.lapso.gdtracker.model.LevelLogEntry;
import com.lapso.gdtracker.model.LevelLogType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LevelLogRepository extends JpaRepository<LevelLogEntry, Long> {
    /** Mas recientes primero (por fecha; el id desempata entradas de la misma operacion). */
    List<LevelLogEntry> findByGameListOrderByCreatedAtDescIdDesc(GameList gameList);

    /** Los 10 movimientos mas recientes, para la caja de la pagina de la lista. */
    List<LevelLogEntry> findTop10ByGameListOrderByCreatedAtDescIdDesc(GameList gameList);

    /** Entrada "añadido" mas reciente de un nivel, buscandolo por su id (entradas automaticas). */
    Optional<LevelLogEntry> findFirstByGameListAndLevelIdAndTypeOrderByCreatedAtDescIdDesc(
            GameList gameList, Long levelId, LevelLogType type);

    /** Igual, pero por nombre (entradas apuntadas a mano, que no tienen id de nivel). */
    Optional<LevelLogEntry> findFirstByGameListAndLevelNameIgnoreCaseAndTypeOrderByCreatedAtDescIdDesc(
            GameList gameList, String levelName, LevelLogType type);

    void deleteByGameList(GameList gameList);
}
