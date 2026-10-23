package com.bgroceries.mapping.dto;

import com.bgroceries.mapping.entity.Fixture;
import com.bgroceries.mapping.entity.LocationCode;
import java.util.List;

public class ResolvedLocationDto {
    private LocationCode location;
    private String canonicalCode;
    private String staffGuideName;
    private String matchedCode;
    private String matchedScheme;
    private List<LocationAliasDto> aliases;
    private FixtureDto fixture;
    private List<StockOnHandDto> stockOnHand;

    public ResolvedLocationDto() {}

    public LocationCode getLocation() { return location; }
    public void setLocation(LocationCode location) { this.location = location; }

    public String getCanonicalCode() { return canonicalCode; }
    public void setCanonicalCode(String canonicalCode) { this.canonicalCode = canonicalCode; }

    public String getStaffGuideName() { return staffGuideName; }
    public void setStaffGuideName(String staffGuideName) { this.staffGuideName = staffGuideName; }

    public String getMatchedCode() { return matchedCode; }
    public void setMatchedCode(String matchedCode) { this.matchedCode = matchedCode; }

    public String getMatchedScheme() { return matchedScheme; }
    public void setMatchedScheme(String matchedScheme) { this.matchedScheme = matchedScheme; }

    public List<LocationAliasDto> getAliases() { return aliases; }
    public void setAliases(List<LocationAliasDto> aliases) { this.aliases = aliases; }

    public FixtureDto getFixture() { return fixture; }
    public void setFixture(FixtureDto fixture) { this.fixture = fixture; }

    public List<StockOnHandDto> getStockOnHand() { return stockOnHand; }
    public void setStockOnHand(List<StockOnHandDto> stockOnHand) { this.stockOnHand = stockOnHand; }
}
