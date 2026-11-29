/*
  Copyright 2012-2022 Udo Klimaschewski

  Licensed under the Apache License, Version 2.0 (the "License");
  you may not use this file except in compliance with the License.
  You may obtain a copy of the License at

      http://www.apache.org/licenses/LICENSE-2.0

  Unless required by applicable law or agreed to in writing, software
  distributed under the License is distributed on an "AS IS" BASIS,
  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
  See the License for the specific language governing permissions and
  limitations under the License.
*/
package com.ezylang.evalex;

import static org.assertj.core.api.Assertions.assertThat;

import com.ezylang.evalex.config.ExpressionConfiguration;
import com.ezylang.evalex.operators.OperatorIfc;
import com.ezylang.evalex.parser.ParseException;
import java.math.MathContext;
import java.math.RoundingMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ExpressionEvaluatorPowerOfTest extends BaseExpressionEvaluatorTest {

  @Test
  void testPrecedenceDefault() throws ParseException, EvaluationException {
    assertThat(evaluate("-2^2")).isEqualTo("4");
  }

  @Test
  void testPrecedenceHigher() throws ParseException, EvaluationException {
    ExpressionConfiguration config =
        ExpressionConfiguration.builder()
            .powerOfPrecedence(OperatorIfc.OPERATOR_PRECEDENCE_POWER_HIGHER)
            .build();

    Expression expression = new Expression("-2^2", config);

    assertThat(expression.evaluate().getStringValue()).isEqualTo("-4");
  }

  @Test
  void testNegativePowerDefaultPrecision() throws ParseException, EvaluationException {
    Expression expression = new Expression("10^(-80)");

    assertThat(expression.evaluate().getNumberValue()).isEqualByComparingTo("1E-80");
  }

  @ParameterizedTest
  @CsvSource({
    "0, HALF_UP, 2^(-1), 0.5",
    "0, HALF_UP, 2^(-2), 0.25",
    "34, HALF_EVEN, 10^(-40), 1E-40",
    "7, HALF_EVEN, 10^(-10), 1E-10",
    "2, UP, 3^(-1), 0.34",
    "34, HALF_EVEN, 2^(-3), 0.125",
    "34, HALF_EVEN, 4^(-0.5), 0.5"
  })
  void testNegativePowerWithMathContext(
      int precision, RoundingMode roundingMode, String input, String expected)
      throws ParseException, EvaluationException {
    ExpressionConfiguration config =
        ExpressionConfiguration.builder()
            .mathContext(new MathContext(precision, roundingMode))
            .build();

    assertThat(new Expression(input, config).evaluate().getNumberValue())
        .isEqualByComparingTo(expected);
  }
}
