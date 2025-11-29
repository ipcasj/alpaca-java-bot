package com.trading.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Immutable record representing an account position.
 */
public record Position(
    @JsonProperty("symbol") String symbol,
    @JsonProperty("qty") int quantity,
    @JsonProperty("market_value") double marketValue,
    @JsonProperty("avg_entry_price") double avgEntryPrice,
    @JsonProperty("unrealized_pl") double unrealizedPL
) {}
