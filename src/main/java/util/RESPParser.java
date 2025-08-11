
package util;

import java.util.Arrays;
import java.util.LinkedList;

import util.exeptions.parseError;

public class RESPParser implements Parser<RESPrespoce> {

  public enum RESP_Symbols {
    SIMPLE_STRING('+'),
    ERROR('-'),
    INTEGER(':'),
    BULK_STRING('$'),
    ARRAY('*'),
    NONE('?');

    RESP_Symbols(char c) {
      // TODO Auto-generated constructor stub
    }

    static RESP_Symbols match(char symbol) {
      switch (symbol) {
        case '+' -> {
          return SIMPLE_STRING;
        }
        case '-' -> {
          return ERROR;
        }
        case ':' -> {
          return INTEGER;
        }
        case '$' -> {
          return BULK_STRING;
        }
        case '*' -> {
          return ARRAY;
        }
        default -> {
          return NONE;
        }
      }
    }

  }

  @Override
  public RESPrespoce parse(String rawRequest) {
    var responce = new LinkedList<>(Arrays.asList(rawRequest.split(" "))).iterator();

    while (responce.hasNext()) {
      var type_lengh = responce.next();
      var type = RESP_Symbols.match(type_lengh.charAt(0));

      switch (type) {
        case ARRAY:

          break;
        case BULK_STRING:
          break;
        case ERROR:
          break;
        case INTEGER:
          break;
        case NONE:
          break;
        case SIMPLE_STRING:
          break;
        default:
          break;

      }
    }

    return null;
  }
}
