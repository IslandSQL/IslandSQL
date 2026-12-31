/*
 * Copyright 2024 Philipp Salvisberg <philipp.salvisberg@gmail.com>
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package ch.islandsql.grammar.util;

import ch.islandsql.grammar.IslandSqlParser;
import ch.islandsql.grammar.ParsingStrategy;
import org.antlr.v4.runtime.atn.DecisionInfo;
import org.antlr.v4.runtime.atn.DecisionState;
import org.antlr.v4.runtime.atn.ParseInfo;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Representation of parser metrics.
 */
public class ParserMetrics {
    private final long time;
    private final long memory;
    private final ParseInfo parseInfo;
    private final ParsingStrategy parsingStrategy;
    private final int llReparses;

    /**
     * Constructor.
     *
     * @param time      Number of nanoseconds spent in the parser.
     * @param memory    Number of bytes used by the parser.
     * @param parseInfo Statistics gathered during profiling of the parser.
     * @param parsingStrategy The strategy used by the parser.
     * @param llReparses Number of LL reparses after a syntax error with SLL.
     */
    public ParserMetrics(long time, long memory, ParseInfo parseInfo, ParsingStrategy parsingStrategy, int llReparses) {
        this.time = time;
        this.memory = memory;
        this.parseInfo = parseInfo;
        this.parsingStrategy = parsingStrategy;
        this.llReparses = llReparses;
    }

    /**
     * Get the number of nanoseconds spent in the parser.
     *
     * @return The number of nanoseconds spent in the parser.
     */
    public long getTime() {
        return time;
    }

    /**
     * Get the number of bytes used by the parser.
     *
     * @return The number of bytes used by the parser.
     */
    public long getMemory() {
        return memory;
    }

    /**
     * Get the object containing statistics gathered during profiling of the parser.
     *
     * @return The object containing statistics gathered during profiling of the parser.
     */
    public ParseInfo getParseInfo() {
        return parseInfo;
    }

    /**
     * Get the strategy used by the parser.
     *
     * @return The strategy used by the parser.
     */
    public ParsingStrategy getParsingStrategy() {
        return parsingStrategy;
    }

    /**
     * Get the number of LL reparses after a syntax error with SLL.
     * The main script and every subtree are parsed separately. Each of them can cause an LL reparse.
     * Always 0 for the strategy {@link ParsingStrategy#LL LL}.
     *
     * @return The number of LL reparses.
     */
    public int getLlReparses() {
        return llReparses;
    }

    /**
     * Get the relevant decision information gathered during profiling of the parser.
     * <p>
     * Relevant are entries with a time spent &gt; 0.
     * The entries are sorted by the time spent in descending order.
     * </p>
     *
     * @return The relevant decision information gathered during profiling of the parser.
     */
    public List<DecisionInfo> getRelevantDecisionInfo() {
        if (getParseInfo() == null) {
            return new ArrayList<>();
        } else {
            return Arrays.stream(getParseInfo().getDecisionInfo())
                    .filter(it -> it.timeInPrediction > 0)
                    .sorted((o1, o2) -> Long.compare(o2.timeInPrediction, o1.timeInPrediction))
                    .collect(Collectors.toList());
        }
    }

    /**
     * Get the text report based on the statistics gathered during profiling of the parser.
     *
     * @return The text report based on the statistics gathered during profiling of the parser.
     */
    public String printProfile() {
        DecimalFormat dft = new DecimalFormat("##,###,##0.000");
        DecimalFormat dfi = new DecimalFormat("###,###,##0");
        DecimalFormat dfp = new DecimalFormat("##0.00");
        StringBuilder sb = new StringBuilder();
        sb.append("Profile\n");
        sb.append("=======\n\n");
        sb.append("Parsing strategy               : ");
        sb.append(getParsingStrategy());
        sb.append("\n");
        sb.append("Number of LL reparses          : ");
        sb.append(dfi.format(getLlReparses()));
        sb.append("\n");
        sb.append("Total memory used by parser    : ");
        sb.append(dfi.format(Math.round((float) getMemory() / 1024)));
        sb.append(" KB\n");
        sb.append("Total time spent in parser     : ");
        sb.append(dft.format((float) getTime() / 1000000));
        sb.append(" ms\n");
        sb.append("Total time recorded by profiler: ");
        sb.append(dft.format(getParseInfo() == null ? 0 : (float) getParseInfo().getTotalTimeInPrediction() / 1000000));
        sb.append(" ms (100%)\n");
        sb.append("\n");
        sb.append("Rule Name (Decision)                          Time (ms) Percent Invocations Lookahead Max Lookahead Ambiguities Errors\n");
        sb.append("---------------------------------------- -------------- ------- ----------- --------- ------------- ----------- ------\n");
        for (DecisionInfo info : getRelevantDecisionInfo()) {
            DecisionState ds = IslandSqlParser._ATN.getDecisionState(info.decision);
            String ruleNameAndDecision = IslandSqlParser.ruleNames[ds.ruleIndex] + " (" + info.decision + ")";
            sb.append(String.format("%-40.40s", ruleNameAndDecision));
            sb.append(String.format("%15s", dft.format((float) info.timeInPrediction / 1000000)));
            sb.append(String.format("%8s", dfp.format((float) 100 * info.timeInPrediction / getParseInfo().getTotalTimeInPrediction())));
            sb.append(String.format("%12s", dfi.format(info.invocations)));
            sb.append(String.format("%10s", dfi.format(info.LL_TotalLook)));
            sb.append(String.format("%14s", dfi.format(info.LL_MaxLook)));
            sb.append(String.format("%12s", dfi.format(info.ambiguities.size())));
            sb.append(String.format("%7s", dfi.format(info.errors.size())));
            sb.append("\n");
        }
        return sb.toString();
    }
}
