package com.knots.backend.models.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.knots.backend.models.dtos.InvariantType;
import com.knots.backend.models.dtos.InvariantsDto;
import com.knots.backend.models.keys.ExperimentStatesKey;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.knots.backend.models.dtos.MoveType;

@Entity
@Data
@NoArgsConstructor
public class ExperimentStates {
    @EmbeddedId
    private ExperimentStatesKey id;
    // Saved by name (e.g. "addTwist"), matching the varchar move_type column.
    @Enumerated(EnumType.STRING)
    private MoveType moveType;
    private String experimentStatus;
    // One column per invariant (alexander_polynomial, determinant, writhe). A new InvariantType
    // needs a column here and a line in getInvariants/setInvariants.
    // Hidden from JSON: the API still sends them together as "invariants".
    @JsonIgnore
    private String alexanderPolynomial;
    @JsonIgnore
    private Long determinant;
    @JsonIgnore
    private Long writhe;
    // subStateNum of the state at stateNum - 1 that this one was made from (null for the start state).
    private Long parentSubStateNum;
    // Where the move was applied, e.g. "strand=3, sign=pos".
    private String moveDetail;

    public ExperimentStates(ExperimentStatesKey id, MoveType moveType, String experimentStatus, InvariantsDto invariants) {
        this(id, moveType, experimentStatus, invariants, null, null);
    }

    public ExperimentStates(ExperimentStatesKey id, MoveType moveType, String experimentStatus, InvariantsDto invariants,
                            Long parentSubStateNum, String moveDetail) {
        this.id = id;
        this.moveType = moveType;
        this.experimentStatus = experimentStatus;
        this.parentSubStateNum = parentSubStateNum;
        this.moveDetail = moveDetail;
        setInvariants(invariants);
    }

    // The columns gathered into one InvariantsDto; null when none are set.
    @Transient
    @JsonProperty("invariants")
    public InvariantsDto getInvariants() {
        if (alexanderPolynomial == null && determinant == null && writhe == null) {
            return null;
        }
        return new InvariantsDto(alexanderPolynomial, determinant, writhe);
    }

    @JsonProperty("invariants")
    public void setInvariants(InvariantsDto invariants) {
        alexanderPolynomial = invariants == null ? null : (String) invariants.get(InvariantType.Alexander_Polynomial);
        determinant = invariants == null ? null : (Long) invariants.get(InvariantType.Determinant);
        writhe = invariants == null ? null : (Long) invariants.get(InvariantType.Writhe);
    }
}
