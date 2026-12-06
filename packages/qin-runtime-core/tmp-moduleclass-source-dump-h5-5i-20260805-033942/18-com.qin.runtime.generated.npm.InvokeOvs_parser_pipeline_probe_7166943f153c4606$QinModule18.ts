// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\packages\java-sdk-js\regex\index.js
// moduleIndex: 18
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule18
const __qesm_m1_e___qin_array_append__ = __qin_global__("__qesm_m1_e___qin_array_append__");
const __qesm_m1_e___qin_java_pattern_regexp__ = __qin_global__("__qesm_m1_e___qin_java_pattern_regexp__");
const __qesm_m7_e___QinJavaLangStringBuilder = __qin_global__("__qesm_m7_e___QinJavaLangStringBuilder");
const __qesm_m18_e___QinJavaUtilRegexPattern = __qin_global__("__qesm_m18_e___QinJavaUtilRegexPattern");
const __qesm_m18_e___QinJavaUtilRegexMatcher = __qin_global__("__qesm_m18_e___QinJavaUtilRegexMatcher");
const __qin_array_append__ = __qin_export_get__(__qesm_m1_e___qin_array_append__);
const __qin_java_pattern_regexp__ = __qin_export_get__(__qesm_m1_e___qin_java_pattern_regexp__);
const __QinJavaLangStringBuilder = __qin_export_get__(__qesm_m7_e___QinJavaLangStringBuilder);
const __QIN_REGEX_CASE_INSENSITIVE: number = 2;
const __QIN_REGEX_MULTILINE: number = 8;
const __QIN_REGEX_DOTALL: number = 32;
class __QinJavaUtilRegexPattern {
  constructor(source: string, flags: number) {
    this.__source = String(source);
    this.__flags = flags;
  }
  static compile(source: string, flags: number): __QinJavaUtilRegexPattern {
    return new __QinJavaUtilRegexPattern(source, flags);
  }
  static quote(literal: string): string {
    const text = String(literal);
    return "\\Q" + text.replace(/\\E/g, "\\E\\\\E\\Q") + "\\E";
  }
  matcher(input: string): __QinJavaUtilRegexMatcher {
    return new __QinJavaUtilRegexMatcher(this, String(input));
  }
  pattern(): string {
    return this.__source;
  }
  flags(): number {
    return this.__flags;
  }
  __jsFlags(extraFlags: string): string {
    let flags = "";
    if ((this.__flags & __QIN_REGEX_CASE_INSENSITIVE) !== 0) flags += "i";
    if ((this.__flags & __QIN_REGEX_MULTILINE) !== 0) flags += "m";
    if ((this.__flags & __QIN_REGEX_DOTALL) !== 0) flags += "s";
    for (let index = 0; index < extraFlags.length; index++) {
      const ch: string = extraFlags.substring(index, index + 1);
      if (flags.indexOf(ch) < 0) flags += ch;
    }
    return flags;
  }
  __regexp(extraFlags: string) {
    return __qin_java_pattern_regexp__(this.__source, this.__jsFlags(extraFlags));
  }
}
class __QinJavaUtilRegexMatcher {
  __pattern: __QinJavaUtilRegexPattern = null as any;
  __input: string = "";
  __regionStart: number = 0;
  __regionEnd: number = 0;
  __searchIndex: number = 0;
  __lastMatchGroups: any[] = null as any;
  __lastMatchStart: number = 0;
  __lastMatchEnd: number = 0;
  __appendPosition: number = 0;

  constructor(pattern: __QinJavaUtilRegexPattern, input: string) {
    this.__pattern = pattern;
    const text = String(input);
    this.__input = text;
    this.__regionStart = 0;
    this.__regionEnd = text.length;
    this.__searchIndex = 0;
    this.__lastMatchGroups = null;
    this.__lastMatchStart = 0;
    this.__lastMatchEnd = 0;
    this.__appendPosition = 0;
  }
  __inputText(): string {
    return this.__input;
  }
  __patternValue(): __QinJavaUtilRegexPattern {
    return this.__pattern;
  }
  __hasLastMatch(): boolean {
    return this.__lastMatchGroups != null;
  }
  __lastGroups(): any[] {
    return this.__lastMatchGroups;
  }
  __lastStartValue(): number {
    return this.__lastMatchStart;
  }
  __lastEndValue(): number {
    return this.__lastMatchEnd;
  }
  static quoteReplacement(text: string): string {
    return String(text).replace(/\\/g, "\\\\").replace(/\$/g, "\\\$");
  }
  region(start: number, end: number): __QinJavaUtilRegexMatcher {
    this.__regionStart = Math.max(0, start);
    this.__regionEnd = Math.min(this.__inputText().length, Math.max(this.__regionStart, end));
    this.__searchIndex = this.__regionStart;
    this.__lastMatchGroups = null;
    return this;
  }
  reset(input: string): __QinJavaUtilRegexMatcher {
    this.__input = String(input);
    this.__regionStart = 0;
    this.__regionEnd = this.__inputText().length;
    this.__searchIndex = 0;
    this.__lastMatchGroups = null;
    this.__appendPosition = 0;
    return this;
  }
  lookingAt(): boolean {
    return this.__matchAtRegionStart(false);
  }
  matches(): boolean {
    return this.__matchAtRegionStart(true);
  }
  find(start: number): boolean {
    const from = start >= 0 ? Math.max(this.__regionStart, start) : this.__searchIndex;
    const boundedFrom = Math.min(Math.max(from, this.__regionStart), this.__regionEnd);
    const re = this.__patternValue().__regexp("");
    const text = this.__inputText().slice(boundedFrom, this.__regionEnd);
    const match: any[] = __qin_java_regex_pattern_exec__(re, text);
    if (match == null) {
      this.__lastMatchGroups = null;
      this.__searchIndex = this.__regionEnd;
      return false;
    }
    this.__storeMatch(match, boundedFrom + text.indexOf(String(match[0] == null ? "" : match[0])));
    const lastStart = this.__lastStartValue();
    const lastEnd = this.__lastEndValue();
    this.__searchIndex = lastEnd === lastStart
      ? Math.min(lastEnd + 1, this.__regionEnd)
      : lastEnd;
    return true;
  }
  group(index: number) {
    if (!this.__hasLastMatch()) {
      throw new Error("No match available");
    }
    const groups = this.__lastGroups();
    const value = groups[index];
    return value == null ? null : value;
  }
  groupCount(): number {
    if (!this.__hasLastMatch()) {
      return 0;
    }
    const groups = this.__lastGroups();
    return Math.max(0, groups.length - 1);
  }
  start(): number {
    if (!this.__hasLastMatch()) throw new Error("No match available");
    return this.__lastStartValue();
  }
  end(): number {
    if (!this.__hasLastMatch()) throw new Error("No match available");
    return this.__lastEndValue();
  }
  replaceAll(replacement: string): string {
    return this.__inputText().replace(this.__patternValue().__regexp("g"), String(replacement));
  }
  appendReplacement(buffer: __QinJavaLangStringBuilder, replacement: string): __QinJavaUtilRegexMatcher {
    if (!this.__hasLastMatch()) {
      throw new Error("No match available");
    }
    const text = this.__inputText().slice(this.__appendPosition, this.__lastStartValue()) + String(replacement);
    this.__append(buffer, text);
    this.__appendPosition = this.__lastEndValue();
    return this;
  }
  appendTail(buffer: __QinJavaLangStringBuilder): __QinJavaLangStringBuilder {
    this.__append(buffer, this.__inputText().slice(this.__appendPosition));
    this.__appendPosition = this.__inputText().length;
    return buffer;
  }
  __matchAtRegionStart(requireFullRegion: boolean): boolean {
    const re = this.__patternValue().__regexp("y");
    const text = this.__inputText().slice(this.__regionStart, this.__regionEnd);
    const match: any[] = __qin_java_regex_pattern_exec__(re, text);
    if (match == null) {
      this.__lastMatchGroups = null;
      return false;
    }
    this.__storeMatch(match, this.__regionStart);
    return !requireFullRegion || this.__lastEndValue() === this.__regionEnd;
  }
  __storeMatch(match: any[], absoluteStart: number) {
    let groups: any[] = [];
    for (let index = 0; index < match.length; index++) {
      groups = __qin_array_append__(groups, match[index] == null ? null : match[index]);
    }
    this.__lastMatchGroups = groups;
    this.__lastMatchStart = absoluteStart;
    this.__lastMatchEnd = absoluteStart + String(match[0] == null ? "" : match[0]).length;
  }
  __append(buffer: __QinJavaLangStringBuilder, text: string): void {
    if (buffer != null) {
      buffer.append(text);
      return;
    }
    throw new TypeError("Matcher append target must support append(value)");
  }
}

const __qesm_init___qesm_m18_e___QinJavaUtilRegexPattern = __qin_export_init__(__qesm_m18_e___QinJavaUtilRegexPattern, __QinJavaUtilRegexPattern);
const __qesm_init___qesm_m18_e___QinJavaUtilRegexMatcher = __qin_export_init__(__qesm_m18_e___QinJavaUtilRegexMatcher, __QinJavaUtilRegexMatcher);