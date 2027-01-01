package com.example.data.curriculum

import kotlin.random.Random

enum class QuestionFormat {
    MULTIPLE_CHOICE,
    TRUE_FALSE,
    SCENARIO_ACTION
}

data class QuizQuestion(
    val id: String,
    val format: QuestionFormat,
    val prompt: String,
    val contextBadge: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class Lesson(
    val id: String,
    val unitId: String,
    val orderIndex: Int,
    val title: String,
    val subtitle: String,
    val xpReward: Long,
    val conceptCards: List<ConceptCard>,
    val questions: List<QuizQuestion>
)

data class ConceptCard(
    val title: String,
    val body: String,
    val takeaway: String
)

enum class UnitAccent {
    MINT, SKY, AMBER, VIOLET
}

data class LearningUnit(
    val id: String,
    val orderIndex: Int,
    val title: String,
    val subtitle: String,
    val accent: UnitAccent,
    val lessons: List<Lesson>
)

object CurriculumCatalog {

    val units: List<LearningUnit> = listOf(
        LearningUnit(
            id = "unit_basics",
            orderIndex = 1,
            title = "Smart Money Basics",
            subtitle = "Foundations before your first trade",
            accent = UnitAccent.MINT,
            lessons = listOf(
                Lesson(
                    id = "u1_l1",
                    unitId = "unit_basics",
                    orderIndex = 1,
                    title = "Risk & Reward",
                    subtitle = "Why higher upside means bigger swings",
                    xpReward = 20L,
                    conceptCards = listOf(
                        ConceptCard(
                            title = "No Free Lunch",
                            body = "Investments that can grow faster usually drop sharper during bad years. Cash feels safe, yet inflation slowly trims its buying power.",
                            takeaway = "Match your risk level to when you need the money."
                        ),
                        ConceptCard(
                            title = "Time Smooths Swings",
                            body = "Over 1 week, markets look unpredictable. Over 10+ years, diversified businesses historically have time to recover and grow.",
                            takeaway = "Short-term goals belong in safe cash; long-term goals can take measured risk."
                        )
                    ),
                    questions = listOf(
                        QuizQuestion(
                            id = "u1_l1_q1",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "You need $5,000 for rent and moving costs in 3 months. Where does it belong?",
                            options = listOf(
                                "High-volatility crypto token",
                                "Safe cash / savings account",
                                "Single startup stock",
                                "Leveraged futures contract"
                            ),
                            correctIndex = 1,
                            explanation = "Money needed soon shouldn't ride market dips. Keeping it in cash protects your deadline."
                        ),
                        QuizQuestion(
                            id = "u1_l1_q2",
                            format = QuestionFormat.TRUE_FALSE,
                            prompt = "True or false: If an investment guarantees 20% profit every month with zero risk, it is probably a scam.",
                            options = listOf("True", "False"),
                            correctIndex = 0,
                            explanation = "Guaranteed sky-high returns with no risk are the classic red flag of financial scams."
                        ),
                        QuizQuestion(
                            id = "u1_l1_q3",
                            format = QuestionFormat.SCENARIO_ACTION,
                            contextBadge = "Scenario",
                            prompt = "Your long-term fund drops 12% in a scary headline week. You don't need the cash for 15 years. Smartest move?",
                            options = listOf(
                                "Panic-sell everything today",
                                "Stay calm and stick to your plan",
                                "Borrow money to double down"
                            ),
                            correctIndex = 1,
                            explanation = "Selling in panic locks in temporary losses. Time horizon matters more than daily headlines."
                        )
                    )
                ),
                Lesson(
                    id = "u1_l2",
                    unitId = "unit_basics",
                    orderIndex = 2,
                    title = "Compound Growth",
                    subtitle = "How returns earn returns",
                    xpReward = 20L,
                    conceptCards = listOf(
                        ConceptCard(
                            title = "The Snowball Effect",
                            body = "When your earnings stay invested, next year's gains grow on top of your original cash AND last year's gains.",
                            takeaway = "Starting early beats trying to pick the perfect day."
                        )
                    ),
                    questions = listOf(
                        QuizQuestion(
                            id = "u1_l2_q1",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "What fuels compounding the most over decades?",
                            options = listOf(
                                "Checking prices every 10 minutes",
                                "Time invested plus reinvested gains",
                                "Only investing after big rallies",
                                "Trading in and out every day"
                            ),
                            correctIndex = 1,
                            explanation = "Compounding accelerates exponentially with time — letting gains stay invested creates the snowball."
                        ),
                        QuizQuestion(
                            id = "u1_l2_q2",
                            format = QuestionFormat.TRUE_FALSE,
                            prompt = "True or false: Investing $100/month starting at age 22 can beat $200/month starting at age 35.",
                            options = listOf("True", "False"),
                            correctIndex = 0,
                            explanation = "Those extra 13 years of compounding can outweigh contributing twice as much cash later."
                        ),
                        QuizQuestion(
                            id = "u1_l2_q3",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "Roughly how long does it take money to double at 7% average annual return (Rule of 72)?",
                            options = listOf("About 3 years", "About 10 years", "About 25 years", "About 50 years"),
                            correctIndex = 1,
                            explanation = "Rule of 72: divide 72 by the return rate. 72 ÷ 7 ≈ 10.3 years."
                        )
                    )
                ),
                Lesson(
                    id = "u1_l3",
                    unitId = "unit_basics",
                    orderIndex = 3,
                    title = "Diversification",
                    subtitle = "Don't bet the farm on one pick",
                    xpReward = 25L,
                    conceptCards = listOf(
                        ConceptCard(
                            title = "Many Baskets",
                            body = "Even famous companies can stumble overnight. Spreading money across industries, countries, and asset types lowers the damage from any single miss.",
                            takeaway = "Diversification is the closest thing to a free lunch in investing."
                        )
                    ),
                    questions = listOf(
                        QuizQuestion(
                            id = "u1_l3_q1",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "Which portfolio is best diversified?",
                            options = listOf(
                                "100% in one EV stock",
                                "50% in one crypto, 50% in another",
                                "Broad index ETF + bond ETF + small growth slice",
                                "Three competing airline stocks"
                            ),
                            correctIndex = 2,
                            explanation = "Mixing different sectors and asset classes keeps one bad trend from sinking your whole portfolio."
                        ),
                        QuizQuestion(
                            id = "u1_l3_q2",
                            format = QuestionFormat.TRUE_FALSE,
                            prompt = "True or false: Holding 4 tech stocks means you are fully diversified.",
                            options = listOf("True", "False"),
                            correctIndex = 1,
                            explanation = "If all 4 stocks are in the same sector, they often rise and fall together."
                        ),
                        QuizQuestion(
                            id = "u1_l3_q3",
                            format = QuestionFormat.SCENARIO_ACTION,
                            contextBadge = "Scenario",
                            prompt = "One hyped stock jumps to 60% of your simulated portfolio. What keeps risk balanced?",
                            options = listOf(
                                "Put the remaining 40% into it too",
                                "Trim part of it to rebalance into broader holdings",
                                "Stop checking your allocation forever"
                            ),
                            correctIndex = 1,
                            explanation = "Rebalancing locks in some gains and stops one swingy position from dominating your future."
                        )
                    )
                )
            )
        ),
        LearningUnit(
            id = "unit_stocks",
            orderIndex = 2,
            title = "Stocks & Ownership",
            subtitle = "Buying real slices of businesses",
            accent = UnitAccent.SKY,
            lessons = listOf(
                Lesson(
                    id = "u2_l1",
                    unitId = "unit_stocks",
                    orderIndex = 1,
                    title = "What Is a Share?",
                    subtitle = "Becoming a tiny co-owner",
                    xpReward = 25L,
                    conceptCards = listOf(
                        ConceptCard(
                            title = "Slices of Real Companies",
                            body = "When you buy a stock share, you own a sliver of that company's future profits and assets. Over time, stock prices follow business earnings.",
                            takeaway = "Stock tickers represent real businesses, not lottery numbers."
                        )
                    ),
                    questions = listOf(
                        QuizQuestion(
                            id = "u2_l1_q1",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "A $10 stock vs. a $500 stock: which company is automatically 'bigger'?",
                            options = listOf(
                                "The $500 stock always",
                                "The $10 stock is always cheaper",
                                "You can't tell without total share count (market cap)",
                                "Whichever ticker is shorter"
                            ),
                            correctIndex = 2,
                            explanation = "Share price alone means nothing — market cap = share price × total shares outstanding."
                        ),
                        QuizQuestion(
                            id = "u2_l1_q2",
                            format = QuestionFormat.TRUE_FALSE,
                            prompt = "True or false: Dividends are cash payments some profitable companies share with stockholders.",
                            options = listOf("True", "False"),
                            correctIndex = 0,
                            explanation = "Mature, steady businesses like consumer staples often reward shareholders with regular dividends."
                        ),
                        QuizQuestion(
                            id = "u2_l1_q3",
                            format = QuestionFormat.SCENARIO_ACTION,
                            contextBadge = "Scenario",
                            prompt = "You're deciding between buying Aura Tech Corp (AURA) purely because friends mention it vs. checking its revenue and risk.",
                            options = listOf(
                                "Buy quickly before missing out (FOMO)",
                                "Read the business summary & check how it fits your plan",
                                "Invest 100% of your virtual cash immediately"
                            ),
                            correctIndex = 1,
                            explanation = "FOMO leads to buying peaks. Always know what a business does and why you own it."
                        )
                    )
                ),
                Lesson(
                    id = "u2_l2",
                    unitId = "unit_stocks",
                    orderIndex = 2,
                    title = "P/E & Valuation",
                    subtitle = "Spotting pricey vs. fair stocks",
                    xpReward = 25L,
                    conceptCards = listOf(
                        ConceptCard(
                            title = "Price-to-Earnings Ratio",
                            body = "The P/E ratio compares a stock's price to $1 of annual profit. A higher P/E usually means investors expect fast future growth — which leaves less room for mistakes.",
                            takeaway = "Great companies can still be bad buys if you overpay."
                        )
                    ),
                    questions = listOf(
                        QuizQuestion(
                            id = "u2_l2_q1",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "If Company X trades at $100 and earns $5 per share annually, what is its P/E ratio?",
                            options = listOf("5", "20", "105", "500"),
                            correctIndex = 1,
                            explanation = "P/E = Price ÷ Earnings per Share = $100 ÷ $5 = 20."
                        ),
                        QuizQuestion(
                            id = "u2_l2_q2",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "A stock with a P/E of 75 misses its growth forecast by a little. Why might it plunge 20%?",
                            options = listOf(
                                "High valuations assume near-perfect future growth",
                                "Earnings don't affect stocks",
                                "Brokers reset prices on Mondays",
                                "P/E ratios cannot go down"
                            ),
                            correctIndex = 0,
                            explanation = "When expectations are sky-high, even small disappointments trigger sharp re-pricing."
                        ),
                        QuizQuestion(
                            id = "u2_l2_q3",
                            format = QuestionFormat.TRUE_FALSE,
                            prompt = "True or false: A low P/E ratio guarantees a stock is a safe bargain.",
                            options = listOf("True", "False"),
                            correctIndex = 1,
                            explanation = "Sometimes a stock looks cheap because profits are shrinking — a 'value trap.'"
                        )
                    )
                ),
                Lesson(
                    id = "u2_l3",
                    unitId = "unit_stocks",
                    orderIndex = 3,
                    title = "Earnings & Emotions",
                    subtitle = "Handling wild earnings days",
                    xpReward = 30L,
                    conceptCards = listOf(
                        ConceptCard(
                            title = "Quarterly Check-Ups",
                            body = "Every 3 months, public companies report revenue, profit, and guidance. Stock jumps often depend on whether results beat expectations — not just whether profit was positive.",
                            takeaway = "Focus on multi-year trends rather than one noisy quarter."
                        )
                    ),
                    questions = listOf(
                        QuizQuestion(
                            id = "u2_l3_q1",
                            format = QuestionFormat.SCENARIO_ACTION,
                            contextBadge = "Earnings Day",
                            prompt = "CloudVerve (CLDV) grows revenue 18% this quarter, yet the stock dips 6% because analysts expected 22%. What caused the dip?",
                            options = listOf(
                                "The company went bankrupt",
                                "Results fell short of market expectations",
                                "Dividends were banned"
                            ),
                            correctIndex = 1,
                            explanation = "Prices already reflect expectations; beating or missing that bar drives short-term reactions."
                        ),
                        QuizQuestion(
                            id = "u2_l3_q2",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "Which habit helps avoid emotional mistakes with individual stocks?",
                            options = listOf(
                                "Checking charts every 5 minutes",
                                "Writing down why you bought before hitting Buy",
                                "Copying anonymous social media picks",
                                "Moving all cash into one hot ticker"
                            ),
                            correctIndex = 1,
                            explanation = "A simple written thesis keeps you anchored when price noise spikes."
                        ),
                        QuizQuestion(
                            id = "u2_l3_q3",
                            format = QuestionFormat.TRUE_FALSE,
                            prompt = "True or false: High-beta growth stocks tend to fall more than defensive staples during market sell-offs.",
                            options = listOf("True", "False"),
                            correctIndex = 0,
                            explanation = "Growth valuations depend heavily on distant future profits, making them extra sensitive to rate and mood shifts."
                        )
                    )
                )
            )
        ),
        LearningUnit(
            id = "unit_etfs",
            orderIndex = 3,
            title = "ETFs & Long-Term Wealth",
            subtitle = "Simple baskets that win over time",
            accent = UnitAccent.AMBER,
            lessons = listOf(
                Lesson(
                    id = "u3_l1",
                    unitId = "unit_etfs",
                    orderIndex = 1,
                    title = "Index ETF Power",
                    subtitle = "Own 500 companies in one tap",
                    xpReward = 25L,
                    conceptCards = listOf(
                        ConceptCard(
                            title = "Instant Diversification",
                            body = "An ETF (Exchange-Traded Fund) bundles dozens or hundreds of stocks or bonds into one ticker you can buy like a stock. Broad index ETFs automatically hold market winners.",
                            takeaway = "Why search for the needle when you can own the haystack?"
                        )
                    ),
                    questions = listOf(
                        QuizQuestion(
                            id = "u3_l1_q1",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "What happens inside a broad 500-company index ETF if one company fails?",
                            options = listOf(
                                "The entire ETF drops to $0",
                                "The other 499 companies absorb almost all the impact",
                                "You owe the company's debt",
                                "Trading is paused for a year"
                            ),
                            correctIndex = 1,
                            explanation = "Broad weighting protects your savings from any single company collapse."
                        ),
                        QuizQuestion(
                            id = "u3_l1_q2",
                            format = QuestionFormat.TRUE_FALSE,
                            prompt = "True or false: Most actively managed funds outperform low-cost index ETFs over 15 years after fees.",
                            options = listOf("True", "False"),
                            correctIndex = 1,
                            explanation = "Long-term studies consistently show high fees drag most active managers below broad index benchmarks."
                        ),
                        QuizQuestion(
                            id = "u3_l1_q3",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "Which type of ETF helps stabilize a portfolio during stock market dips?",
                            options = listOf(
                                "Single-sector meme ETF",
                                "Core Bond Shield ETF",
                                "3x leveraged tech ETF",
                                "Micro-cap biotech ETF"
                            ),
                            correctIndex = 1,
                            explanation = "High-grade bonds typically experience smaller swings and cushion equity downturns."
                        )
                    )
                ),
                Lesson(
                    id = "u3_l2",
                    unitId = "unit_etfs",
                    orderIndex = 2,
                    title = "Expense Ratios",
                    subtitle = "Small fees eat big wealth",
                    xpReward = 25L,
                    conceptCards = listOf(
                        ConceptCard(
                            title = "Mind the Fee",
                            body = "Every ETF charges a yearly percentage fee called an expense ratio. A 0.03% fee costs $3 per year on $10,000, while a 1.00% fee costs $100 — every single year, win or lose.",
                            takeaway = "You can't control market returns, but you CAN control your fees."
                        )
                    ),
                    questions = listOf(
                        QuizQuestion(
                            id = "u3_l2_q1",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "On $10,000 invested, how much yearly fee does a 0.04% expense ratio charge?",
                            options = listOf("$400", "$40", "$4", "$0.40"),
                            correctIndex = 2,
                            explanation = "$10,000 × 0.0004 = $4 per year — leaving nearly 100% of compounding with you."
                        ),
                        QuizQuestion(
                            id = "u3_l2_q2",
                            format = QuestionFormat.TRUE_FALSE,
                            prompt = "True or false: You only pay an ETF's expense ratio in years when the fund goes up.",
                            options = listOf("True", "False"),
                            correctIndex = 1,
                            explanation = "Expense ratios are deducted automatically every year regardless of performance."
                        ),
                        QuizQuestion(
                            id = "u3_l2_q3",
                            format = QuestionFormat.SCENARIO_ACTION,
                            contextBadge = "Compare Funds",
                            prompt = "Two ETFs track the exact same 500 stocks. Fund A charges 0.03%; Fund B charges 0.65%. Which wins over 20 years?",
                            options = listOf(
                                "Fund A — lower fees compound faster",
                                "Fund B — higher price means better stocks",
                                "Both end up identical"
                            ),
                            correctIndex = 0,
                            explanation = "For identical holdings, lower cost always keeps thousands more dollars in your pocket."
                        )
                    )
                ),
                Lesson(
                    id = "u3_l3",
                    unitId = "unit_etfs",
                    orderIndex = 3,
                    title = "Dollar-Cost Averaging",
                    subtitle = "Automate away bad timing",
                    xpReward = 30L,
                    conceptCards = listOf(
                        ConceptCard(
                            title = "Steady Wins the Race",
                            body = "Investing a fixed dollar amount on a regular schedule (Dollar-Cost Averaging) automatically buys fewer shares when prices are high and more shares when prices dip.",
                            takeaway = "Consistency removes the stress of guessing the 'bottom.'"
                        )
                    ),
                    questions = listOf(
                        QuizQuestion(
                            id = "u3_l3_q1",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "With Dollar-Cost Averaging, what happens automatically when prices dip?",
                            options = listOf(
                                "Your fixed dollar amount buys more shares",
                                "Your account stops investing",
                                "You pay double fees",
                                "Your older shares expire"
                            ),
                            correctIndex = 0,
                            explanation = "Lower prices let the same recurring deposit pick up extra units for the recovery."
                        ),
                        QuizQuestion(
                            id = "u3_l3_q2",
                            format = QuestionFormat.TRUE_FALSE,
                            prompt = "True or false: Waiting on the sidelines in cash for a 'perfect crash' can miss years of market gains.",
                            options = listOf("True", "False"),
                            correctIndex = 0,
                            explanation = "Time in the market usually beats trying to time the market."
                        ),
                        QuizQuestion(
                            id = "u3_l3_q3",
                            format = QuestionFormat.SCENARIO_ACTION,
                            contextBadge = "Strategy Check",
                            prompt = "You receive $500 extra each month to practice building wealth. What is the cleanest beginner plan?",
                            options = listOf(
                                "Wait 18 months until headlines feel totally calm",
                                "Automate recurring buys into a diversified low-cost ETF",
                                "Chase whichever ticker rose 30% yesterday"
                            ),
                            correctIndex = 1,
                            explanation = "Automated investing builds discipline and keeps emotions out of the driver's seat."
                        )
                    )
                )
            )
        ),
        LearningUnit(
            id = "unit_crypto",
            orderIndex = 4,
            title = "Crypto Literacy & Safety",
            subtitle = "Understand risks, volatility & scams",
            accent = UnitAccent.VIOLET,
            lessons = listOf(
                Lesson(
                    id = "u4_l1",
                    unitId = "unit_crypto",
                    orderIndex = 1,
                    title = "Blockchain Basics",
                    subtitle = "Plain-English ledger concepts",
                    xpReward = 25L,
                    conceptCards = listOf(
                        ConceptCard(
                            title = "Shared Digital Ledger",
                            body = "A blockchain is a shared database verified by thousands of computers instead of a single company. Smart-contract chains let developers run transparent code directly on that ledger.",
                            takeaway = "Cool technology does NOT automatically mean a token is a safe investment."
                        )
                    ),
                    questions = listOf(
                        QuizQuestion(
                            id = "u4_l1_q1",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "What makes a blockchain different from a traditional spreadsheet?",
                            options = listOf(
                                "It's always free to use",
                                "It's a distributed ledger verified by a network, not one owner",
                                "Prices never drop on a blockchain",
                                "It hides every password safely by default"
                            ),
                            correctIndex = 1,
                            explanation = "Decentralized consensus lets participants verify records without relying on one central admin."
                        ),
                        QuizQuestion(
                            id = "u4_l1_q2",
                            format = QuestionFormat.TRUE_FALSE,
                            prompt = "True or false: Simulated stablecoins like PegDollar (STBL) are designed to stay near $1.00 rather than double in value.",
                            options = listOf("True", "False"),
                            correctIndex = 0,
                            explanation = "Stable-value tokens aim to track a reference currency, though peg risks can still exist in the real world."
                        ),
                        QuizQuestion(
                            id = "u4_l1_q3",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "What does '24/7 market' mean for digital asset volatility?",
                            options = listOf(
                                "Prices only change during bank hours",
                                "Sharp swings can happen overnight, on weekends, and holidays",
                                "Losses are refunded on Sundays",
                                "Volatility is automatically capped at 2%"
                            ),
                            correctIndex = 1,
                            explanation = "Non-stop trading means news hits price instantly at any hour — increasing emotional pressure."
                        )
                    )
                ),
                Lesson(
                    id = "u4_l2",
                    unitId = "unit_crypto",
                    orderIndex = 2,
                    title = "Volatility & Sizing",
                    subtitle = "Surviving 50% drawdowns",
                    xpReward = 30L,
                    conceptCards = listOf(
                        ConceptCard(
                            title = "Asymmetry of Losses",
                            body = "A 50% drop takes a 100% gain just to get back to even. Because crypto assets swing wildly, prudent learners keep any high-volatility exposure strictly sized.",
                            takeaway = "Position size is your best defense against extreme swings."
                        )
                    ),
                    questions = listOf(
                        QuizQuestion(
                            id = "u4_l2_q1",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "If a $1,000 position drops 50% to $500, what gain does it need to recover to $1,000?",
                            options = listOf("25%", "50%", "75%", "100%"),
                            correctIndex = 3,
                            explanation = "$500 must double (+100%) to climb back to $1,000 — steep losses hurt disproportionately!"
                        ),
                        QuizQuestion(
                            id = "u4_l2_q2",
                            format = QuestionFormat.SCENARIO_ACTION,
                            contextBadge = "Risk Check",
                            prompt = "A simulated crypto token (SOLX) rallies 40% in 4 days. You want to practice responsibly. Which choice fits smart sizing?",
                            options = listOf(
                                "Sell all your ETFs to go 100% all-in",
                                "Keep high-volatility assets to a small slice of your portfolio",
                                "Ignore your risk limit because it went up"
                            ),
                            correctIndex = 1,
                            explanation = "Keeping volatile positions modest lets you participate in learning without jeopardizing core stability."
                        ),
                        QuizQuestion(
                            id = "u4_l2_q3",
                            format = QuestionFormat.TRUE_FALSE,
                            prompt = "True or false: High upside headlines usually come with equally high downside risk.",
                            options = listOf("True", "False"),
                            correctIndex = 0,
                            explanation = "Volatility cuts both ways — the same asset that jumps 15% can drop 15% right after."
                        )
                    )
                ),
                Lesson(
                    id = "u4_l3",
                    unitId = "unit_crypto",
                    orderIndex = 3,
                    title = "Spotting Scams",
                    subtitle = "Red flags every learner must know",
                    xpReward = 35L,
                    conceptCards = listOf(
                        ConceptCard(
                            title = "Protect Your Keys & Sanity",
                            body = "Legitimate projects never DM you asking for seed phrases, passwords, or 'double your deposit' transfers. Urgency, hype-only promises, and celebrity impersonators are top scam signals.",
                            takeaway = "When pressured to act 'RIGHT NOW,' hit pause immediately."
                        )
                    ),
                    questions = listOf(
                        QuizQuestion(
                            id = "u4_l3_q1",
                            format = QuestionFormat.MULTIPLE_CHOICE,
                            prompt = "Which message is an obvious scam red flag?",
                            options = listOf(
                                "Educational guide explaining diversification",
                                "'Send 1 token now and our bot sends 2 back in 5 minutes!'",
                                "Quarterly earnings summary on an official investor page",
                                "A warning to never share recovery phrases"
                            ),
                            correctIndex = 1,
                            explanation = "'Send X to receive 2X' giveaway schemes are guaranteed theft with irreversible transfers."
                        ),
                        QuizQuestion(
                            id = "u4_l3_q2",
                            format = QuestionFormat.TRUE_FALSE,
                            prompt = "True or false: Legitimate support agents will sometimes ask for your 12-word recovery phrase to verify your account.",
                            options = listOf("True", "False"),
                            correctIndex = 1,
                            explanation = "Never share a recovery phrase or private password with anyone — genuine support never needs it."
                        ),
                        QuizQuestion(
                            id = "u4_l3_q3",
                            format = QuestionFormat.SCENARIO_ACTION,
                            contextBadge = "Security Alert",
                            prompt = "A social media post claims a brand-new coin will '100x guaranteed by Friday' with a countdown timer. What do you do?",
                            options = listOf(
                                "Click the link and connect quickly",
                                "Ignore it — artificial urgency and guaranteed returns are classic hype traps",
                                "Share the link with friends so they join early"
                            ),
                            correctIndex = 1,
                            explanation = "Countdown timers hijack impulse decisions. Real long-term investing never depends on 5-minute hype."
                        )
                    )
                )
            )
        )
    )

    val allLessons: List<Lesson> by lazy { units.flatMap { it.lessons } }

    fun findLesson(lessonId: String): Lesson? = allLessons.firstOrNull { it.id == lessonId }

    fun buildDailyQuiz(isoDate: String): Lesson {
        val seed = isoDate.hashCode().toLong()
        val allQuestions = allLessons.flatMap { it.questions }
        val shuffled = allQuestions.shuffled(Random(seed)).take(5)
        return Lesson(
            id = "daily_quiz_$isoDate",
            unitId = "daily",
            orderIndex = 0,
            title = "Daily Quiz",
            subtitle = "5 fresh questions across stocks, ETFs & crypto",
            xpReward = 40L,
            conceptCards = emptyList(),
            questions = shuffled
        )
    }

    fun isLessonUnlocked(lesson: Lesson, completedIds: Set<String>): Boolean {
        val index = allLessons.indexOfFirst { it.id == lesson.id }
        if (index <= 0) return true
        return completedIds.contains(lesson.id) || completedIds.contains(allLessons[index - 1].id)
    }
}
