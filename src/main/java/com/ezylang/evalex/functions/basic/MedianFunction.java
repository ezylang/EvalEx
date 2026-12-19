/*
  Copyright 2012-2026 Udo Klimaschewski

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
package com.ezylang.evalex.functions.basic;

import com.ezylang.evalex.EvaluationException;
import com.ezylang.evalex.Expression;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.functions.AbstractFunction;
import com.ezylang.evalex.functions.FunctionParameter;
import com.ezylang.evalex.parser.Token;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Returns the median of the numeric arguments, with recursive support for arrays.
 *
 * @author oswaldo.bapvic.jr
 * @since 3.9.0
 */
@FunctionParameter(name = "firstValue")
@FunctionParameter(name = "additionalValues", isVarArg = true)
public class MedianFunction extends AbstractFunction {
  private static final BigDecimal TWO = BigDecimal.valueOf(2);

  @Override
  public EvaluationValue evaluate(
      Expression expression, Token functionToken, EvaluationValue... parameterValues)
      throws EvaluationException {
    MathContext mathContext = expression.getConfiguration().getMathContext();
    BigDecimal median = median(mathContext, functionToken, parameterValues);
    return expression.convertValue(median);
  }

  private BigDecimal median(
      MathContext mathContext, Token functionToken, EvaluationValue... parameterValues)
      throws EvaluationException {
    List<BigDecimal> values = new ArrayList<>();
    for (EvaluationValue parameter : parameterValues) {
      collectValues(parameter, values);
    }

    if (values.isEmpty()) {
      throw new EvaluationException(functionToken, "Cannot compute median of an empty value set");
    }

    Collections.sort(values);

    int size = values.size();
    int mid = size / 2;

    if (size % 2 == 1) {
      return values.get(mid);
    }

    BigDecimal lower = values.get(mid - 1);
    BigDecimal upper = values.get(mid);
    return lower.add(upper, mathContext).divide(TWO, mathContext);
  }

  private void collectValues(EvaluationValue parameter, List<BigDecimal> target) {
    if (parameter.isArrayValue()) {
      for (EvaluationValue element : parameter.getArrayValue()) {
        collectValues(element, target);
      }
      return;
    }
    target.add(parameter.getNumberValue());
  }
}
