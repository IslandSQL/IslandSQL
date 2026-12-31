/*
 * Copyright 2026 Philipp Salvisberg <philipp.salvisberg@gmail.com>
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
package ch.islandsql.grammar;

import org.antlr.v4.runtime.atn.PredictionMode;

/**
 * Supported strategies to parse a SQL script.
 */
public enum ParsingStrategy {
    /**
     * Parse once with the prediction mode {@link PredictionMode#LL LL}.
     */
    LL,

    /**
     * Parse with the prediction mode {@link PredictionMode#SLL SLL} and stop at the first syntax error.
     * In this case, parse again with the prediction mode {@link PredictionMode#LL LL}, since
     * the input might still be valid. Syntax errors are always reported by the second parse.
     * The default strategy.
     * <p>
     * Is typically faster than {@link #LL}, especially for scripts with a lot of
     * <code>insert</code> statements. However, it is slightly slower if the second parse is necessary.
     * </p>
     */
    SLL_WITH_LL_FALLBACK
}
