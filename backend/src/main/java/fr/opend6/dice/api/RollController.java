package fr.opend6.dice.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.opend6.dice.domain.DiceRoller;
import fr.opend6.dice.domain.DieCode;
import fr.opend6.dice.domain.DifficultyLevel;
import fr.opend6.dice.domain.Resolution;
import fr.opend6.dice.domain.RollOptions;
import fr.opend6.dice.domain.RollResult;
import fr.opend6.dice.domain.WildDieResult;

import java.util.List;

/**
 * POST /api/rolls
 * { "dieCode": "3D+2", "difficulty": 15, "spendCharacterPoint": false, "spendFatePoint": false }
 */
@RestController
@RequestMapping("/api/rolls")
public class RollController {

    private final DiceRoller roller;

    public RollController(DiceRoller roller) {
        this.roller = roller;
    }

    public record RollRequest(
            @NotBlank String dieCode,
            @Min(1) Integer difficulty,
            Boolean spendCharacterPoint,
            Boolean spendFatePoint) {

        RollOptions toOptions() {
            return new RollOptions(Boolean.TRUE.equals(spendCharacterPoint), Boolean.TRUE.equals(spendFatePoint));
        }
    }

    public record WildDieDto(List<Integer> rolls, boolean criticalFailure, boolean counted) {
        static WildDieDto from(WildDieResult d) {
            return new WildDieDto(d.rolls(), d.criticalFailure(), d.counted());
        }
    }

    public record ResolutionDto(boolean success, int margin, String degree, String degreeLabel,
                                boolean tie, String difficultyLevel) {
        static ResolutionDto from(Resolution res, int difficulty) {
            return new ResolutionDto(res.success(), res.margin(), res.degree().name(),
                    res.degree().label(), res.tie(),
                    DifficultyLevel.forValue(difficulty).label());
        }
    }

    public record RollResponse(
            String dieCode,
            List<Integer> normalDice,
            List<Integer> cancelledDice,
            List<WildDieDto> wildDice,
            int pips,
            int total,
            boolean criticalFailure,
            ResolutionDto resolution) {

        static RollResponse from(RollResult r, ResolutionDto resolution) {
            return new RollResponse(r.dieCode().toString(), r.normalDice(), r.cancelledDice(),
                    r.wildDice().stream().map(WildDieDto::from).toList(),
                    r.pips(), r.total(), r.criticalFailure(), resolution);
        }
    }

    @PostMapping
    public RollResponse roll(@Valid @RequestBody RollRequest request) {
        RollResult result = roller.roll(DieCode.parse(request.dieCode()), request.toOptions());

        ResolutionDto resolution = request.difficulty() == null
                ? null
                : ResolutionDto.from(result.against(request.difficulty()), request.difficulty());

        return RollResponse.from(result, resolution);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail invalidRequest(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }
}