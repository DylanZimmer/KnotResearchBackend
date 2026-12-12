package com.knots.backend.models.dtos.experiments;

import com.knots.backend.models.dtos.InvariantsDto;

import java.util.List;

// Body for /run_experiment_with_goal. goal lists only the invariants that have to match,
// e.g. {"values": {"Determinant": 1, "Alexander_Polynomial": "1"}}.
// maxDepth (optional) is the most moves any branch may use: a knot that hasn't hit the goal
// after that many moves stops with "Stopped: Depth Limit Reached". null means no limit.
public record GoalExperimentRequest(
        List<MoveRequest<?, ?>> moveRequests,
        InvariantsDto goal,
        Boolean branch,
        Integer maxDepth
) {}
