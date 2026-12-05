package nl.ricoapon.year2026.day5;

public interface Operation {
    long apply(long in);
    default long applyPart2(long in) {
        long result = apply(in);
        if (result >= 10000) {
            return in;
        } else {
            return result;
        }
    }

    static Operation of(String operationAsString) {
        if (operationAsString.contains("bksp")) {
            return new Backspace();
        } else if (operationAsString.contains("oct")) {
            return new Octal();
        } else if (operationAsString.contains("->")) {
            return new Replace(
                    Integer.parseInt(operationAsString.substring(1, 2)),
                    Integer.parseInt(operationAsString.substring(4, 5))
            );
        } else if (operationAsString.contains("/")) {
            return new Divide(Integer.parseInt(operationAsString.substring(2, 3)));
        } else if (operationAsString.contains("*")) {
            return new Multiply(Integer.parseInt(operationAsString.substring(2, 3)));
        } else {
            return new Append(Integer.parseInt(operationAsString.substring(1, 2)));
        }
    }

    record Append(int digit) implements Operation {
        @Override
        public long apply(long in) {
            if (in == 0L) {
                return digit;
            }

            return Long.parseLong(String.valueOf(in) + digit);
        }
    }

    record Multiply(int digit) implements Operation {
        @Override
        public long apply(long in) {
            return in * digit;
        }
    }

    record Divide(int digit) implements Operation {
        @Override
        public long apply(long in) {
            return Math.floorDiv(in, digit);
        }
    }

    record Replace(int from, int to) implements Operation {
        @Override
        public long apply(long in) {
            return Long.parseLong(String.valueOf(in).replaceAll(String.valueOf(from), String.valueOf(to)));
        }
    }

    record Octal() implements Operation {
        @Override
        public long apply(long in) {
            int power = (int) Math.floor(Math.log(in) / Math.log(8));
            long newValue = 0;

            while (in > 0) {
                if (Math.pow(8, power) <= in) {
                    newValue = (long) (newValue + Math.pow(10, power));
                    in = (long) (in - Math.pow(8, power));
                } else {
                    power--;
                }
            }

            return newValue;
        }
    }

    record Backspace() implements Operation {
        @Override
        public long apply(long in) {
            String result = String.valueOf(in).substring(0, String.valueOf(in).length() - 1);
            if (result.isBlank()) {
                return 0;
            }
            return Long.parseLong(result);
        }
    }

    // Not an actual operation, but one that makes life easier for getting all combinations.
    record DoNothing() implements Operation {
        @Override
        public long apply(long in) {
            return in;
        }
    }
}
