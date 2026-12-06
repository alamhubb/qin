// sourceFile: D:\project\qkyproject\qinall\qin\examples\ovs-cssts-demos\qin-ovs-cssts-generated-ts-slime-demo\.qin\runtime\npm-host\node_modules\@qin\java-sdk-js\io\streams.js
// moduleIndex: 8
// className: com.qin.runtime.generated.npm.InvokeOvs_parser_pipeline_probe_07082ad75029ee8a$QinModule8
const __qesm_m8_e___QinJavaIoByteArrayOutputStream = __qin_global__("__qesm_m8_e___QinJavaIoByteArrayOutputStream");
const __qesm_m8_e___QinJavaIoByteArrayInputStream = __qin_global__("__qesm_m8_e___QinJavaIoByteArrayInputStream");
const __qesm_m8_e___QinJavaIoDataOutputStream = __qin_global__("__qesm_m8_e___QinJavaIoDataOutputStream");
const __qesm_m8_e___QinJavaIoDataInputStream = __qin_global__("__qesm_m8_e___QinJavaIoDataInputStream");
const __qesm_m8_e___QinJavaUtilZipGZIPOutputStream = __qin_global__("__qesm_m8_e___QinJavaUtilZipGZIPOutputStream");
const __qesm_m8_e___QinJavaUtilZipGZIPInputStream = __qin_global__("__qesm_m8_e___QinJavaUtilZipGZIPInputStream");
const __qesm_m8_e___QinJavaUtilBase64 = __qin_global__("__qesm_m8_e___QinJavaUtilBase64");
var gzipSync = __qin_global__("gzipSync");
var gunzipSync = __qin_global__("gunzipSync");
function __qin_bytes(value) {
  if (value == null) return new Uint8Array();
  if (value instanceof Uint8Array) return value;
  if (Array.isArray(value)) return Uint8Array.from(value.map((item) => Number(item) & 0xff));
  if (typeof value === "string") return new TextEncoder().encode(value);
  if (value.buffer instanceof ArrayBuffer) {
    return new Uint8Array(value.buffer, value.byteOffset || 0, value.byteLength);
  }
  return Uint8Array.from([Number(value) & 0xff]);
}

function __qin_concat(left, right) {
  const result = new Uint8Array(left.length + right.length);
  result.set(left, 0);
  result.set(right, left.length);
  return result;
}
class __QinJavaIoByteArrayOutputStream {
  constructor(_size) {
    this.__bytes = new Uint8Array();
  }
  write(value, offset, length) {
    const bytes = __qin_bytes(value);
    const start = offset == null ? 0 : Number(offset);
    const count = length == null ? bytes.length - start : Number(length);
    this.__bytes = __qin_concat(this.__bytes, bytes.slice(start, start + count));
  }
  toByteArray() {
    return new Uint8Array(this.__bytes);
  }
  size() {
    return this.__bytes.length;
  }
  close() {}
}
class __QinJavaIoByteArrayInputStream {
  constructor(bytes) {
    this.__bytes = __qin_bytes(bytes);
    this.__offset = 0;
  }
  read() {
    if (this.__offset >= this.__bytes.length) return -1;
    return this.__bytes[this.__offset++];
  }
  readBytes(length) {
    const count = Number(length);
    const end = Math.min(this.__offset + count, this.__bytes.length);
    const result = this.__bytes.slice(this.__offset, end);
    this.__offset = end;
    return result;
  }
  readAllBytes() {
    return this.readBytes(this.__bytes.length - this.__offset);
  }
  close() {}
}
class __QinJavaIoDataOutputStream {
  constructor(output) {
    this.__output = output;
  }
  write(value, offset, length) {
    this.__output.write(value, offset, length);
  }
  writeInt(value) {
    const number = Number(value) | 0;
    this.write([number >>> 24, number >>> 16, number >>> 8, number]);
  }
  writeByte(value) {
    this.write([Number(value) & 0xff]);
  }
  writeBoolean(value) {
    this.writeByte(value ? 1 : 0);
  }
  writeUTF(value) {
    const bytes = new TextEncoder().encode(String(value));
    if (bytes.length > 65535) throw new Error("encoded string too long: " + bytes.length);
    this.writeByte(bytes.length >>> 8);
    this.writeByte(bytes.length);
    this.write(bytes);
  }
  close() {
    if (this.__output && typeof this.__output.close === "function") this.__output.close();
  }
}
class __QinJavaIoDataInputStream {
  constructor(input) {
    this.__input = input;
  }
  __readUnsignedByte() {
    const value = this.__input.read();
    if (value < 0) throw new Error("EOFException");
    return value & 0xff;
  }
  readInt() {
    const value = (this.__readUnsignedByte() << 24)
      | (this.__readUnsignedByte() << 16)
      | (this.__readUnsignedByte() << 8)
      | this.__readUnsignedByte();
    return value | 0;
  }
  readByte() {
    const value = this.__readUnsignedByte();
    return value > 127 ? value - 256 : value;
  }
  readBoolean() {
    return this.__readUnsignedByte() !== 0;
  }
  readUTF() {
    const length = (this.__readUnsignedByte() << 8) | this.__readUnsignedByte();
    return new TextDecoder().decode(this.__input.readBytes(length));
  }
  read() {
    return this.__input.read();
  }
  close() {
    if (this.__input && typeof this.__input.close === "function") this.__input.close();
  }
}
class __QinJavaUtilZipGZIPOutputStream {
  constructor(output) {
    this.__output = output;
    this.__buffer = new __QinJavaIoByteArrayOutputStream();
  }
  write(value, offset, length) {
    this.__buffer.write(value, offset, length);
  }
  close() {
    this.__output.write(new Uint8Array(gzipSync(this.__buffer.toByteArray())));
  }
}
class __QinJavaUtilZipGZIPInputStream extends __QinJavaIoByteArrayInputStream {
  constructor(input) {
    super(new Uint8Array(gunzipSync(input.readAllBytes())));
  }
}
const __QinJavaUtilBase64 = {
  getEncoder() {
    return {
      encodeToString(bytes) {
        if (typeof Buffer !== "undefined") {
          return Buffer.from(__qin_bytes(bytes)).toString("base64");
        }
        let binary = "";
        for (const byte of __qin_bytes(bytes)) binary += String.fromCharCode(byte);
        return btoa(binary);
      }
    };
  },
  getDecoder() {
    return {
      decode(text) {
        if (typeof Buffer !== "undefined") {
          return new Uint8Array(Buffer.from(String(text), "base64"));
        }
        const binary = atob(String(text));
        const bytes = new Uint8Array(binary.length);
        for (let index = 0; index < binary.length; index++) bytes[index] = binary.charCodeAt(index);
        return bytes;
      }
    };
  }
};
const __qesm_init___qesm_m8_e___QinJavaUtilBase64 = __qin_export_init__(__qesm_m8_e___QinJavaUtilBase64, __QinJavaUtilBase64);

const __qesm_init___qesm_m8_e___QinJavaIoByteArrayOutputStream = __qin_export_init__(__qesm_m8_e___QinJavaIoByteArrayOutputStream, __QinJavaIoByteArrayOutputStream);
const __qesm_init___qesm_m8_e___QinJavaIoByteArrayInputStream = __qin_export_init__(__qesm_m8_e___QinJavaIoByteArrayInputStream, __QinJavaIoByteArrayInputStream);
const __qesm_init___qesm_m8_e___QinJavaIoDataOutputStream = __qin_export_init__(__qesm_m8_e___QinJavaIoDataOutputStream, __QinJavaIoDataOutputStream);
const __qesm_init___qesm_m8_e___QinJavaIoDataInputStream = __qin_export_init__(__qesm_m8_e___QinJavaIoDataInputStream, __QinJavaIoDataInputStream);
const __qesm_init___qesm_m8_e___QinJavaUtilZipGZIPOutputStream = __qin_export_init__(__qesm_m8_e___QinJavaUtilZipGZIPOutputStream, __QinJavaUtilZipGZIPOutputStream);
const __qesm_init___qesm_m8_e___QinJavaUtilZipGZIPInputStream = __qin_export_init__(__qesm_m8_e___QinJavaUtilZipGZIPInputStream, __QinJavaUtilZipGZIPInputStream);