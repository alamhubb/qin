// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\packages\java-sdk-js\tooling\virtual-path.js
// moduleIndex: 42
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_7166943f153c4606$QinModule42
const __qesm_m42_e___QinJavaIoFile = __qin_global__("__qesm_m42_e___QinJavaIoFile");
const __qesm_m42_e___QinJavaNioFilePath = __qin_global__("__qesm_m42_e___QinJavaNioFilePath");
const __qesm_m42_e___QinJavaNioFilePaths = __qin_global__("__qesm_m42_e___QinJavaNioFilePaths");
const __qesm_m42_e___QinJavaNioFileFiles = __qin_global__("__qesm_m42_e___QinJavaNioFileFiles");
const __qesm_m42_e___QinJavaIoFileWriter = __qin_global__("__qesm_m42_e___QinJavaIoFileWriter");
const __qesm_m42_e___QinJavaIoBufferedWriter = __qin_global__("__qesm_m42_e___QinJavaIoBufferedWriter");
function __qin_java_io_file_separator() {
  return globalThis.__qinJavaFileSeparator == null
    ? "/"
    : String(globalThis.__qinJavaFileSeparator);
}

function __qin_java_io_file_separator_char_code() {
  const sep = __qin_java_io_file_separator();
  return sep.length === 0 ? 47 : sep.charCodeAt(0);
}

function __qin_java_io_file_is_separator_code(code) {
  return code === 47 || code === 92;
}

function __qin_java_io_file_drive_prefix(path) {
  const text = String(path == null ? "" : path);
  if (text.length < 2 || text.charAt(1) !== ":") {
    return "";
  }
  const code = text.charCodeAt(0);
  const isUpper = code >= 65 && code <= 90;
  const isLower = code >= 97 && code <= 122;
  return isUpper || isLower ? text.slice(0, 2) : "";
}

function __qin_java_io_file_join(parent, child) {
  const sep = __qin_java_io_file_separator();
  const left = String(parent == null ? "" : parent);
  const right = String(child == null ? "" : child);
  if (left.length === 0) {
    return right;
  }
  if (right.length === 0) {
    return left;
  }
  const lastCode = left.charCodeAt(left.length - 1);
  return __qin_java_io_file_is_separator_code(lastCode) ? left + right : left + sep + right;
}

function __qin_java_io_file_normalize(path) {
  const text = String(path == null ? "" : path);
  if (text.length === 0) {
    return text;
  }
  const sep = __qin_java_io_file_separator();
  const sepCode = __qin_java_io_file_separator_char_code();
  let normalized = "";
  for (let i = 0; i < text.length; i++) {
    const code = text.charCodeAt(i);
    normalized += __qin_java_io_file_is_separator_code(code)
      ? String.fromCharCode(sepCode)
      : text.charAt(i);
  }
  const prefix = __qin_java_io_file_drive_prefix(normalized);
  let rest = prefix.length === 0 ? normalized : normalized.slice(prefix.length);
  const absolute = rest.startsWith(sep);
  const parts = [];
  let part = "";
  for (let i = 0; i <= rest.length; i++) {
    const atEnd = i === rest.length;
    const ch = atEnd ? "" : rest.charAt(i);
    if (!atEnd && ch !== sep) {
      part += ch;
      continue;
    }
    if (part.length === 0 || part === ".") {
      part = "";
      continue;
    }
    if (part === "..") {
      if (parts.length > 0 && parts[parts.length - 1] !== "..") {
        parts.pop();
      } else if (!absolute) {
        parts.push(part);
      }
      part = "";
      continue;
    }
    parts.push(part);
    part = "";
  }
  const body = parts.join(sep);
  return prefix + (absolute ? sep : "") + body;
}

function __qin_java_io_file_configured_exists(path) {
  const normalized = __qin_java_io_file_normalize(path);
  const hook = globalThis.__qinJavaFileExists;
  if (typeof hook === "function") {
    return !!hook(normalized);
  }
  const files = globalThis.__qinJavaExistingFiles;
  if (files == null) {
    return false;
  }
  if (typeof files.has === "function") {
    return !!(files.has(normalized) || files.has(String(path)));
  }
  if (Array.isArray(files)) {
    return files.indexOf(normalized) >= 0 || files.indexOf(String(path)) >= 0;
  }
  if (typeof files === "object") {
    return !!(files[normalized] || files[String(path)]);
  }
  return false;
}
class __QinJavaIoFile {
  constructor(...__qin_args) {
    const pathOrParent = __qin_args.length > 0 ? __qin_args[0] : null;
    const child = __qin_args.length > 1 ? __qin_args[1] : null;
    if (__qin_args.length >= 2) {
      const parentPath = String(pathOrParent == null ? "" : pathOrParent);
      this.__path = __qin_java_io_file_join(parentPath, child);
    } else {
      this.__path = String(pathOrParent == null ? "" : pathOrParent);
    }
    this.__path = __qin_java_io_file_normalize(this.__path);
  }
  getPath() {
    return this.__path;
  }
  getAbsolutePath() {
    return this.__path;
  }
  getParentFile() {
    const sep = __qin_java_io_file_separator();
    const currentPath = String(this.__path == null ? "" : this.__path);
    if (currentPath == null || currentPath.length === 0) {
      return null;
    }
    let end = currentPath.length;
    while (end > 1 && __qin_java_io_file_is_separator_code(currentPath.charCodeAt(end - 1))) {
      end--;
    }
    const trimmed = String(currentPath.slice(0, end));
    let index = -1;
    for (let i = trimmed.length - 1; i >= 0; i--) {
      if (__qin_java_io_file_is_separator_code(trimmed.charCodeAt(i))) {
        index = i;
        break;
      }
    }
    if (index < 0) {
      return null;
    }
    if (index === 0) {
      return new __QinJavaIoFile(trimmed.charAt(0));
    }
    const drivePrefix = String(__qin_java_io_file_drive_prefix(trimmed));
    if (index === 2 && drivePrefix.length > 0) {
      return new __QinJavaIoFile(trimmed.slice(0, 3));
    }
    return new __QinJavaIoFile(trimmed.slice(0, index));
  }
  exists() {
    return __qin_java_io_file_configured_exists(this.__path);
  }
  equals(other) {
    return other instanceof __QinJavaIoFile && String(other) === String(this.__path);
  }
  toString() {
    return this.__path;
  }
}
__QinJavaIoFile.separator = __qin_java_io_file_separator();
class __QinJavaNioFilePath {
  constructor(path) {
    this.__path = path == null ? "" : String(path);
  }
  getParent() {
    const __qin_parent = new __QinJavaIoFile(this.__path).getParentFile();
    return __qin_parent == null ? null : new __QinJavaNioFilePath(__qin_parent.getPath());
  }
  toString() {
    return this.__path;
  }
}
class __QinJavaNioFilePaths {
  static get(first, ...more) {
    let joinedPath = first == null ? "" : String(first);
    for (const part of more) {
      joinedPath = __qin_java_io_file_join(joinedPath, part == null ? "" : String(part));
    }
    return new __QinJavaNioFilePath(joinedPath);
  }
}
class __QinJavaNioFileFiles {
  static exists(path) {
    return false;
  }
  static createDirectories(path) {
    return path;
  }
}
class __QinJavaIoFileWriter {
  constructor(filePath, append = false) {
    this.filePath = filePath;
    this.append = append;
    this.buffer = "";
  }
  write(message) {
    this.buffer += message == null ? "null" : String(message);
  }
  flush() {}
  close() {}
}
class __QinJavaIoBufferedWriter {
  constructor(writer) {
    this.writer = writer;
  }
  write(message) {
    if (this.writer && typeof this.writer.write === "function") {
      this.writer.write(message);
    }
  }
  newLine() {
    this.write("\n");
  }
  flush() {
    if (this.writer && typeof this.writer.flush === "function") {
      this.writer.flush();
    }
  }
  close() {
    if (this.writer && typeof this.writer.close === "function") {
      this.writer.close();
    }
  }
}

const __qesm_init___qesm_m42_e___QinJavaIoFile = __qin_export_init__(__qesm_m42_e___QinJavaIoFile, __QinJavaIoFile);
const __qesm_init___qesm_m42_e___QinJavaNioFilePath = __qin_export_init__(__qesm_m42_e___QinJavaNioFilePath, __QinJavaNioFilePath);
const __qesm_init___qesm_m42_e___QinJavaNioFilePaths = __qin_export_init__(__qesm_m42_e___QinJavaNioFilePaths, __QinJavaNioFilePaths);
const __qesm_init___qesm_m42_e___QinJavaNioFileFiles = __qin_export_init__(__qesm_m42_e___QinJavaNioFileFiles, __QinJavaNioFileFiles);
const __qesm_init___qesm_m42_e___QinJavaIoFileWriter = __qin_export_init__(__qesm_m42_e___QinJavaIoFileWriter, __QinJavaIoFileWriter);
const __qesm_init___qesm_m42_e___QinJavaIoBufferedWriter = __qin_export_init__(__qesm_m42_e___QinJavaIoBufferedWriter, __QinJavaIoBufferedWriter);