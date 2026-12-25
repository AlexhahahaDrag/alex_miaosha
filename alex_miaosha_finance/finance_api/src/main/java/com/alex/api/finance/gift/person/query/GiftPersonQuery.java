package com.alex.api.finance.gift.person.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "GiftPersonQuery", description = "gift person query")
public class GiftPersonQuery implements Serializable {

    @Schema(description = "keyword")
    private String keyword;

    @Schema(description = "relation type")
    private String relationType;

    @Schema(description = "relation grade")
    private String relationGrade;

    @Schema(description = "relation status: ACTIVE | GENERAL | DISTANT")
    private String relationStatus;

    @Schema(description = "person scope: CONTACT | ORG_MEMBER | ALL")
    private String personScope;
}
