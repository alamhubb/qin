import {
  __qin_java_regex_pattern_compile__,
  __qin_java_regex_matcher__,
  __qin_java_regex_matcher_region__,
  __qin_java_regex_matcher_reset__,
  __qin_java_regex_matcher_looking_at__,
  __qin_java_regex_matcher_matches__,
  __qin_java_regex_matcher_find__,
  __qin_java_regex_matcher_group__,
  __qin_java_regex_matcher_group_count__,
  __qin_java_regex_matcher_start__,
  __qin_java_regex_matcher_end__,
  __qin_java_regex_matcher_replace_all__,
  __qin_java_regex_matcher_append_replacement__,
  __qin_java_regex_matcher_append_tail__
} from "../core/runtime.js";
import { __QinJavaLangStringBuilder } from "../lang/string-builder.js";

const __QIN_REGEX_CASE_INSENSITIVE         = 2;
const __QIN_REGEX_MULTILINE         = 8;
const __QIN_REGEX_DOTALL         = 32;

export class __QinJavaUtilRegexPattern {
  constructor(source        , flags        ) {
    this.__source = String(source);
    this.__flags = flags;
    this.__nativePattern = __qin_java_regex_pattern_compile__(this.__source, this.__flags);
  }
  static compile(source        , flags        )                            {
    return new __QinJavaUtilRegexPattern(source, flags);
  }
  static quote(literal        )         {
    const text = String(literal);
    return "\\Q" + text.replace(/\\E/g, "\\E\\\\E\\Q") + "\\E";
  }
  matcher(input        )                            {
    return new __QinJavaUtilRegexMatcher(this, String(input));
  }
  __nativePatternValue() {
    return this.__nativePattern;
  }
  pattern()         {
    return this.__source;
  }
  flags()         {
    return this.__flags;
  }
}
export class __QinJavaUtilRegexMatcher {
  constructor(pattern                           , input        ) {
    this.__pattern = pattern;
    this.__nativeMatcher = __qin_java_regex_matcher__(pattern.__nativePatternValue(), input);
  }
  region(start        , end        )                            {
    __qin_java_regex_matcher_region__(this.__nativeMatcher, start, end);
    return this;
  }
  reset(input        )                            {
    __qin_java_regex_matcher_reset__(this.__nativeMatcher, input);
    return this;
  }
  lookingAt()          {
    return __qin_java_regex_matcher_looking_at__(this.__nativeMatcher);
  }
  matches()          {
    return __qin_java_regex_matcher_matches__(this.__nativeMatcher);
  }
  find(start        )          {
    return __qin_java_regex_matcher_find__(this.__nativeMatcher, start);
  }
  group(index        ) {
    return __qin_java_regex_matcher_group__(this.__nativeMatcher, index);
  }
  groupCount()         {
    return __qin_java_regex_matcher_group_count__(this.__nativeMatcher);
  }
  start()         {
    return __qin_java_regex_matcher_start__(this.__nativeMatcher);
  }
  end()         {
    return __qin_java_regex_matcher_end__(this.__nativeMatcher);
  }
  replaceAll(replacement        )         {
    return __qin_java_regex_matcher_replace_all__(this.__nativeMatcher, replacement);
  }
  appendReplacement(buffer                            , replacement        )                            {
    __qin_java_regex_matcher_append_replacement__(this.__nativeMatcher, buffer, replacement);
    return this;
  }
  appendTail(buffer                            )                             {
    return __qin_java_regex_matcher_append_tail__(this.__nativeMatcher, buffer);
  }
}
