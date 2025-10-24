package vn.iuh.fit.document_service.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum MatchingAlgorithm {
    ANY("ANY", "Matches if any of the rules apply"),
    ALL("ALL", "Matches only if all rules apply"),
    EXACT("EXACT", "Matches exact values"),
    REGEX("REGEX", "Matches using regular expressions"),
    FUZZY("FUZZY", "Matches using fuzzy logic"),
    AUTO("AUTO", "Automatically selects the best matching algorithm"),
    MANUAL("MANUAL", "Manual matching by user");

    private String algorithm;
    private String description;
}
