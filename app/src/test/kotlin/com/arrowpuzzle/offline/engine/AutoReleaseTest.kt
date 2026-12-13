package com.arrowpuzzle.offline.engine

import org.junit.Assert.assertTrue
import org.junit.Test

class AutoReleaseTest {
    @Test
    fun blockedTappedArrowExitsAutomaticallyWhenPathClears() {
        var verified = 0
        for (lvl in 8..40) {
            val level = PuzzleGenerator.generateLevel(lvl)
            var s = GameStateMachine.startLevel(level)
            val w = level.mask.width; val h = level.mask.height
            val blocked = level.arrows.firstOrNull { !PuzzleSolver.isClear(it, level.arrows, w, h) } ?: continue
            s = GameStateMachine.tapArrow(s, blocked.id).state
            assertTrue(blocked.id in s.pendingArrowIds)
            for (id in PuzzleSolver.solve(level).solutionOrder) {
                if (id == blocked.id) break
                if (id in s.clearedArrowIds || s.status != GameStatus.PLAYING) continue
                s = GameStateMachine.tapArrow(s, id).state
            }
            assertTrue("auto-release failed at level $lvl", blocked.id in s.clearedArrowIds)
            verified++
        }
        assertTrue(verified > 0)
    }
}
