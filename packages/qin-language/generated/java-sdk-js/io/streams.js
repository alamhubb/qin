import { gzipSync, gunzipSync } from "node:zlib";
import { __qin_java_utf8_decode__ } from "../core/runtime.js";

export class __QinJavaIoOutputStream {
  write(_value, _offset, _length) {}
  close() {}
}

export class __QinJavaIoInputStream {
  read()         {
    return -1;
  }
  readBytes(_length)        {
    return [];
  }
  readAllBytes()        {
    return [];
  }
  close() {}
}

function __qin_bytes(value)        {
  if (value == null) return [];
  if (Array.isArray(value)) {
    const result = [];
    for (let index = 0; index < value.length; index++) {
      result.push(Number(value[index]) & 0xff);
    }
    return result;
  }
  return [Number(value) & 0xff];
}

function __qin_concat(left, right)        {
  const result = [];
  for (let index = 0; index < left.length; index++) result.push(left[index]);
  for (let index = 0; index < right.length; index++) result.push(right[index]);
  return result;
}

function __qin_count(items)         {
  let count = 0;
  for (let index = 0; index < items.length; index++) count++;
  return count;
}

export class __QinJavaIoByteArrayOutputStream extends __QinJavaIoOutputStream {
  __bytes        = [];
  constructor(_size) {
    this.__bytes = [];
  }
  write(value, offset, length) {
    const bytes = __qin_bytes(value);
    let start = 0;
    if (offset != null) start = Number(offset);
    let end = bytes.length;
    if (length != null) {
      const requestedEnd = start + Number(length);
      if (requestedEnd < end) end = requestedEnd;
    }
    const chunk = [];
    for (let index = start; index < end; index++) chunk.push(bytes[index]);
    this.__bytes = __qin_concat(this.__bytes, chunk);
  }
  toByteArray()        {
    return this.__bytes;
  }
  size()         {
    return this.__bytes.length;
  }
  close() {}
}

export class __QinJavaIoByteArrayInputStream extends __QinJavaIoInputStream {
  __bytes        = [];
  __offset         = 0;
  constructor(bytes) {
    this.__bytes = __qin_bytes(bytes);
    this.__offset = 0;
  }
  read()         {
    if (this.__offset >= this.__bytes.length) return -1;
    return this.__bytes[this.__offset++];
  }
  readBytes(length)        {
    const count = Number(length);
    const end = Math.min(this.__offset + count, this.__bytes.length);
    const result = [];
    for (let index = this.__offset; index < end; index++) result.push(this.__bytes[index]);
    this.__offset = end;
    return result;
  }
  readAllBytes()        {
    return this.readBytes(this.__bytes.length - this.__offset);
  }
  close() {}
}

export class __QinJavaIoDataOutputStream {
  __output                         ;
  constructor(output                         ) {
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
    this.writeByte(value === true ? 1 : 0);
  }
  writeUTF(value) {
    const bytes = __qin_bytes(String(value));
    const byteCount = __qin_count(bytes);
    if (byteCount > 65535) throw new Error("encoded string too long: " + byteCount);
    this.writeByte(byteCount >>> 8);
    this.writeByte(byteCount);
    this.write(bytes);
  }
  close() {
    if (this.__output && typeof this.__output.close === "function") this.__output.close();
  }
}

export class __QinJavaIoDataInputStream {
  __input                        ;
  constructor(input                        ) {
    this.__input = input;
  }
  __readUnsignedByte()         {
    const value = this.__input.read();
    if (value < 0) throw new Error("EOFException");
    return value & 0xff;
  }
  readInt()         {
    const value = (this.__readUnsignedByte() << 24)
      | (this.__readUnsignedByte() << 16)
      | (this.__readUnsignedByte() << 8)
      | this.__readUnsignedByte();
    return value | 0;
  }
  readByte()         {
    const value = this.__readUnsignedByte();
    return value > 127 ? value - 256 : value;
  }
  readBoolean()          {
    return this.__readUnsignedByte() !== 0;
  }
  readUTF()         {
    const length = (this.__readUnsignedByte() << 8) | this.__readUnsignedByte();
    return __qin_java_utf8_decode__(this.__input.readBytes(length));
  }
  read()         {
    return this.__input.read();
  }
  close() {
    if (this.__input && typeof this.__input.close === "function") this.__input.close();
  }
}

export class __QinJavaUtilZipGZIPOutputStream extends __QinJavaIoOutputStream {
  __output                         ;
  __buffer                                  ;
  constructor(output                         ) {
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

export class __QinJavaUtilZipGZIPInputStream extends __QinJavaIoByteArrayInputStream {
  constructor(input                        ) {
    super(new Uint8Array(gunzipSync(input.readAllBytes())));
  }
}

export const __QinJavaUtilBase64 = {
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
