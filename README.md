# Alpaca Trading Bot

A modern **hybrid algorithmic trading bot** built with Java 23, featuring dynamic strategy switching based on market regime detection.

## Features

- 🔄 **Hybrid Strategy System** - Automatically switches between Mean Reversion and Trend Following
- 📊 **Market Regime Detection** - Uses volatility analysis to select optimal strategy
- 🏦 **Paper Trading** - Safe testing with Alpaca's simulated trading environment
- 🧪 **Backtesting Engine** - Test strategies against historical data
- 🚀 **Modern Java 23** - Records, sealed interfaces, pattern matching, proper logging
- 📦 **Maven Build** - Professional project structure and dependency management

## Architecture

```
└── com.trading
    ├── bot/           - Main trading bot application
    ├── api/           - Alpaca API client and models
    ├── strategy/      - Trading strategies and manager
    ├── backtesting/   - Backtesting engine
    └── config/        - Configuration management
```

## Prerequisites

- Java 23 or higher
- Maven 3.6+
- Alpaca Paper Trading account ([Sign up free](https://app.alpaca.markets/))

## Quick Start

### 1. Get API Keys

1. Create a free account at [Alpaca Markets](https://app.alpaca.markets/)
2. Choose **Paper Trading** (no money required)
3. Generate API keys from your dashboard

### 2. Configure

Copy the template and add your keys:

```bash
cd test-trade
cp src/main/resources/config.properties.template config.properties
```

Edit `config.properties`:
```properties
APCA_API_KEY_ID=your_key_here
APCA_API_SECRET_KEY=your_secret_here
APCA_API_BASE_URL=https://paper-api.alpaca.markets
```

### 3. Build

```bash
mvn clean compile
```

### 4. Run Backtest (Recommended First)

Test the strategy with simulated data:

```bash
mvn exec:java -Dexec.mainClass="com.trading.backtesting.Backtester"
```

### 5. Run Live Bot (Paper Trading)

```bash
mvn exec:java -Dexec.mainClass="com.trading.bot.TradingBot"
```

Or using the main class configuration:

```bash
mvn exec:java
```

## How It Works

The bot implements a **hybrid strategy system** that dynamically selects between two strategies based on market conditions:

### Strategies

1. **Mean Reversion** (Low Volatility Markets)
   - Buys when price drops below the 20-day moving average
   - Sells when price rises above the average
   - Best for range-bound, sideways markets

2. **Trend Following** (High Volatility Markets)
   - Buys when price crosses above the moving average
   - Sells when price falls below the average  
   - Best for trending markets

### Regime Detection

The `StrategyManager` analyzes the last 20 days of market data to calculate volatility:
- **Volatility > 1.5%** → Use Trend Following
- **Volatility ≤ 1.5%** → Use Mean Reversion

## Project Structure

```
test-trade/
├── pom.xml                           # Maven configuration
├── config.properties                 # Your API keys (gitignored)
├── src/
│   └── main/
│      ├── java/com/trading/
│      │   ├── bot/
│      │   │   └── TradingBot.java           # Main application
│      │   ├── api/
│      │   │   ├── AlpacaClient.java         # API client
│      │   │   └── model/
│      │   │       ├── Bar.java              # Market data record
│      │   │       └── Position.java         # Position record
│      │   ├── strategy/
│      │   │   ├── TradingSignal.java        # Sealed signal interface
│      │   │   ├── TradingStrategy.java      # Strategy interface
│      │   │   ├── MeanReversionStrategy.java
│      │   │   ├── TrendFollowingStrategy.java
│      │   │   └── StrategyManager.java      # Regime detector
│      │   ├── backtesting/
│      │   │   └── Backtester.java           # Backtesting engine
│      │   └── config/
│      │       └── Config.java               # Configuration loader
│      └── resources/
│          ├── logback.xml                    # Logging configuration
│          └── config.properties.template     # Template for API keys
└── target/                           # Compiled classes (Maven)
```

## Modern Java Features

This project showcases Java 23 best practices:

- **Records** - Immutable data models (`Bar`, `Position`)
- **Sealed Interfaces** - Type-safe trading signals
- **Pattern Matching** - Switch expressions for signal handling
- **SLF4J + Logback** - Professional logging
- **Jackson** - Modern JSON parsing
- **Optional** - Null safety
- **Streams API** - Functional data processing

## Safety Features

- ✅ **Paper Trading Only** - No real money at risk
- ✅ **API Keys Protected** - Gitignored configuration file
- ✅ **Logged Execution** - Full audit trail in `trading-bot.log`
- ✅ **Error Handling** - Graceful failures with logging

## Logs

The bot creates two log outputs:
- **Console**: INFO level and above
- **File**: `trading-bot.log` - DEBUG level, full history

## Next Steps

- **Add More Strategies**: Implement RSI, MACD, Bollinger Bands
- **Multi-Symbol Trading**: Expand beyond SPY
- **Risk Management**: Add stop-loss and position sizing
- **Real-Time Alerts**: Telegram/Email notifications
- **Historical Backtesting**: Load real CSV data
- **Live Trading**: Switch to `https://api.alpaca.markets` (requires verification)

## License

MIT

## Disclaimer

This is educational software. Trading involves risk. Always test thoroughly with paper trading before considering live trading.
