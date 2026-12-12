package com.knots.backend.services;

import com.knots.backend.models.dtos.Placement;
import com.knots.backend.models.dtos.Sign;
import com.knots.backend.models.entities.FullNotation;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;

class ConnectSumTest {
    private final FullNotationMovesService moves = new FullNotationMovesService();

    private List<FullNotation> diagram(long knotId, int[] cids, Map<Integer, Sign> signs) {
        int n = cids.length;
        List<FullNotation> rows = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            rows.add(new FullNotation(knotId, (long) cids[i], i % 2 == 0 ? Placement.over : Placement.under,
                    (long) cids[(i + n - 1) % n], (long) cids[(i + 1) % n], (long) ((i + n - 1) % n), (long) i, signs.get(cids[i])));
        }
        return rows;
    }

    private List<FullNotation> trefoil() {
        return diagram(1L, new int[]{1, 2, 3, 1, 2, 3}, Map.of(1, Sign.pos, 2, Sign.pos, 3, Sign.pos));
    }

    private List<FullNotation> figureEight() {
        return diagram(2L, new int[]{1, 2, 3, 1, 4, 3, 2, 4}, Map.of(1, Sign.pos, 2, Sign.neg, 3, Sign.neg, 4, Sign.pos));
    }

    @Test
    void connectSumIsOneConsistentKnotForEveryStrandPair() {
        var k1 = trefoil();
        var k2 = figureEight();
        for (long s1 = 0; s1 < k1.size(); s1++) {
            for (long s2 = 0; s2 < k2.size(); s2++) {
                var sum = moves.connectSum(k1, s1, k2, s2);
                assertThat(sum).hasSize(k1.size() + k2.size());

                // Every strand enters and leaves exactly once, and the cid links agree.
                Set<Long> strands = new HashSet<>();
                sum.forEach(r -> { strands.add(r.getStrandBefore()); strands.add(r.getStrandAfter()); });
                assertThat(strands).containsExactlyInAnyOrderElementsOf(LongStream.range(0, 14).boxed().toList());
                for (Long strand : strands) {
                    var into = sum.stream().filter(r -> r.getStrandAfter().equals(strand)).toList();
                    var outOf = sum.stream().filter(r -> r.getStrandBefore().equals(strand)).toList();
                    assertThat(into).hasSize(1);
                    assertThat(outOf).hasSize(1);
                    assertThat(into.get(0).getCidAfter()).isEqualTo(outOf.get(0).getCrossingId());
                    assertThat(outOf.get(0).getCidBefore()).isEqualTo(into.get(0).getCrossingId());
                }
                // Crossings 1..7, each with two passages.
                Map<Long, Long> perCrossing = new HashMap<>();
                sum.forEach(r -> perCrossing.merge(r.getCrossingId(), 1L, Long::sum));
                assertThat(perCrossing.keySet()).containsExactlyInAnyOrderElementsOf(LongStream.rangeClosed(1, 7).boxed().toList());
                assertThat(perCrossing.values()).allMatch(c -> c == 2);

                // A single component that visits all 14 passages.
                assertThat(moves.getCidList(sum)).hasSize(14);
                // Still a planar diagram: c + 2 faces.
                assertThat(moves.getOrientedBoundaries(sum)).hasSize(7 + 2);
                assertThat(sum).allMatch(r -> r.getKnotId() == 1L);
            }
        }
    }

    @Test
    void inputsAreNotModified() {
        var k1 = trefoil();
        var k2 = figureEight();
        var k1Copy = new ArrayList<>(k1.stream().map(fn -> new FullNotation(fn.getKnotId(), fn.getCrossingId(), fn.getPlacement(),
                fn.getCidBefore(), fn.getCidAfter(), fn.getStrandBefore(), fn.getStrandAfter(), fn.getSign())).toList());
        moves.connectSum(k1, 2L, k2, 3L);
        assertThat(k1).isEqualTo(k1Copy);
        assertThat(k2).isEqualTo(figureEight());
    }
}
