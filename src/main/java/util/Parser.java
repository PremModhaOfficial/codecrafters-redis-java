package util;

import util.exeptions.parseError;

@FunctionalInterface
public interface Parser<T> {

  T parse(String rawRequest) throws parseError;
}
