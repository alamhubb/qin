package com.qin.lang.backend.jvm;

import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.ir.QinIrProgram;

import java.util.List;
import java.util.Map;

/**
 * Proves generated TypeScript-style varargs constructors evaluate constructor
 * arguments left-to-right before packing the Object[] dispatcher argument.
 */
public final class QinJvmGeneratedConstructorVarargsEvaluationOrderSmokeTestMain {
    private QinJvmGeneratedConstructorVarargsEvaluationOrderSmokeTestMain() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("qin.dynamicSemanticMode", "error");
        String source = """
                class VarargsOrderReader {
                  __qin_field_cursor: number | null = 0 as any

                  constructor() {
                    this.__qin_field_cursor = 0.0
                  }

                  readInt(): number {
                    const value: number = this.__qin_field_cursor
                    this.__qin_field_cursor = this.__qin_field_cursor + 1.0
                    return value
                  }

                  readIndexes(): any {
                    return [this.readInt(), this.readInt()]
                  }
                }

                class VarargsOrderProbe {
                  __qin_field_groupId: number | null = 0 as any
                  __qin_field_branchIndexes: any = null as any
                  __qin_field_orderedDefaultBranchIndex: number | null = 0 as any
                  __qin_field_marker: number | null = 0 as any

                  constructor(...__qin_args: any[]) {
                    if (__qin_args.length === 4) {
                      const groupId: any = __qin_args[0]
                      const branchIndexes: any = __qin_args[1]
                      const orderedDefaultBranchIndex: any = __qin_args[2]
                      const marker: any = __qin_args[3]
                      this.__qin_constructor_VarargsOrderProbe_4_0(
                        groupId, branchIndexes, orderedDefaultBranchIndex, marker)
                      return
                    }
                    throw new Error("Unsupported constructor")
                  }

                  __qin_constructor_VarargsOrderProbe_4_0(
                    groupId: number,
                    branchIndexes: any,
                    orderedDefaultBranchIndex: number,
                    marker: number
                  ): void {
                    this.__qin_field_groupId = groupId
                    this.__qin_field_branchIndexes = branchIndexes
                    this.__qin_field_orderedDefaultBranchIndex = orderedDefaultBranchIndex
                    this.__qin_field_marker = marker
                  }

                  static create(): any {
                    let reader: VarargsOrderReader = new VarargsOrderReader()
                    return new VarargsOrderProbe(
                      reader.readInt(),
                      reader.readIndexes(),
                      reader.readInt(),
                      reader.readInt())
                  }

                  groupId(): number { return this.__qin_field_groupId }
                  branchIndexes(): any { return this.__qin_field_branchIndexes }
                  orderedDefaultBranchIndex(): number { return this.__qin_field_orderedDefaultBranchIndex }
                  marker(): number { return this.__qin_field_marker }
                }

                class DataInputOrderProbe {
                  __qin_field_groupId: number | null = 0 as any
                  __qin_field_branchIndexes: any = null as any
                  __qin_field_orderedDefaultBranchIndex: number | null = 0 as any
                  __qin_field_marker: any = null as any

                  constructor(...__qin_args: any[]) {
                    if (__qin_args.length === 4) {
                      const groupId: any = __qin_args[0]
                      const branchIndexes: any = __qin_args[1]
                      const orderedDefaultBranchIndex: any = __qin_args[2]
                      const marker: any = __qin_args[3]
                      this.__qin_constructor_DataInputOrderProbe_4_0(
                        groupId, branchIndexes, orderedDefaultBranchIndex, marker)
                      return
                    }
                    throw new Error("Unsupported constructor")
                  }

                  __qin_constructor_DataInputOrderProbe_4_0(
                    groupId: number,
                    branchIndexes: any,
                    orderedDefaultBranchIndex: number,
                    marker: any
                  ): void {
                    this.__qin_field_groupId = groupId
                    this.__qin_field_branchIndexes = branchIndexes
                    this.__qin_field_orderedDefaultBranchIndex = orderedDefaultBranchIndex
                    this.__qin_field_marker = marker
                  }

                  static readIntegers(input: __QinJavaIoDataInputStream): any {
                    let count: number = input.readInt()
                    let values: __QinJavaUtilArrayList = new __QinJavaUtilArrayList()
                    for (let index: number = 0.0; index < count; index++) {
                      values.add(input.readInt())
                    }
                    return values
                  }

                  static readMarker(input: __QinJavaIoDataInputStream): any {
                    if (!input.readBoolean()) {
                      return null
                    }
                    let kind: number = input.readUnsignedByte()
                    let modeCount: number = input.readInt()
                    for (let mode: number = 0.0; mode < modeCount; mode++) {
                      input.readUTF()
                    }
                    let nodeCount: number = input.readInt()
                    for (let node: number = 0.0; node < nodeCount; node++) {
                      input.readInt()
                      input.readInt()
                      DataInputOrderProbe.readIntegers(input)
                      DataInputOrderProbe.readIntegers(input)
                    }
                    let edgeCount: number = input.readInt()
                    for (let edge: number = 0.0; edge < edgeCount; edge++) {
                      input.readInt()
                      if (input.readBoolean()) {
                        input.readUTF()
                      }
                      input.readInt()
                    }
                    return new DataInputMarker(kind, nodeCount, edgeCount)
                  }

                  static create(): any {
                    let bytes: __QinJavaIoByteArrayOutputStream = new __QinJavaIoByteArrayOutputStream()
                    let output: __QinJavaIoDataOutputStream = new __QinJavaIoDataOutputStream(bytes)
                    output.writeInt(0.0)
                    output.writeInt(2.0)
                    output.writeInt(1.0)
                    output.writeInt(2.0)
                    output.writeInt(3.0)
                    output.writeBoolean(true)
                    output.writeByte(2.0)
                    output.writeInt(1.0)
                    output.writeUTF("")
                    output.writeInt(2.0)
                    output.writeInt(0.0)
                    output.writeInt(1.0)
                    output.writeInt(0.0)
                    output.writeInt(0.0)
                    output.writeInt(1.0)
                    output.writeInt(0.0)
                    output.writeInt(1.0)
                    output.writeInt(0.0)
                    output.writeInt(1.0)
                    output.writeInt(0.0)
                    output.writeInt(1.0)
                    output.writeInt(0.0)
                    output.writeBoolean(false)
                    output.writeInt(1.0)
                    output.close()
                    let input: __QinJavaIoDataInputStream = new __QinJavaIoDataInputStream(
                      new __QinJavaIoByteArrayInputStream(bytes.toByteArray()))
                    return new DataInputOrderProbe(
                      input.readInt(),
                      DataInputOrderProbe.readIntegers(input),
                      input.readInt(),
                      DataInputOrderProbe.readMarker(input))
                  }

                  groupId(): number { return this.__qin_field_groupId }
                  branchIndexes(): any { return this.__qin_field_branchIndexes }
                  orderedDefaultBranchIndex(): number { return this.__qin_field_orderedDefaultBranchIndex }
                  marker(): any { return this.__qin_field_marker }
                }

                class DataInputMarker {
                  __qin_field_kind: number | null = 0 as any
                  __qin_field_nodeCount: number | null = 0 as any
                  __qin_field_edgeCount: number | null = 0 as any

                  constructor(kind: number, nodeCount: number, edgeCount: number) {
                    this.__qin_field_kind = kind
                    this.__qin_field_nodeCount = nodeCount
                    this.__qin_field_edgeCount = edgeCount
                  }

                  kind(): number { return this.__qin_field_kind }
                  nodeCount(): number { return this.__qin_field_nodeCount }
                  edgeCount(): number { return this.__qin_field_edgeCount }
                }
                """;

        QinIrProgram program = new QinFrontendLowerer().lowerSource(source);
        Map<String, byte[]> compiled = new QinJvmDeclarationClassEmitter().compileAllClasses(program);
        Loader loader = new Loader(QinJvmGeneratedConstructorVarargsEvaluationOrderSmokeTestMain.class.getClassLoader());
        loader.define("VarargsOrderReader", compiled.get("VarargsOrderReader"));
        loader.define("DataInputMarker", compiled.get("DataInputMarker"));
        Class<?> probeClass = loader.define("VarargsOrderProbe", compiled.get("VarargsOrderProbe"));
        Object probe = probeClass.getMethod("create").invoke(null);

        Object groupId = probeClass.getMethod("groupId").invoke(probe);
        Object branchIndexes = probeClass.getMethod("branchIndexes").invoke(probe);
        Object orderedDefault = probeClass.getMethod("orderedDefaultBranchIndex").invoke(probe);
        Object marker = probeClass.getMethod("marker").invoke(probe);

        if (!numberEquals(groupId, 0.0d)
                || !numberEquals(orderedDefault, 3.0d)
                || !numberEquals(marker, 4.0d)
                || !(branchIndexes instanceof List<?> list)
                || list.size() != 2
                || !numberEquals(list.get(0), 1.0d)
                || !numberEquals(list.get(1), 2.0d)) {
            throw new IllegalStateException(
                    "Constructor varargs arguments were not evaluated left-to-right: "
                            + "groupId=" + groupId
                            + ", branchIndexes=" + branchIndexes
                            + ", orderedDefault=" + orderedDefault
                            + ", marker=" + marker);
        }

        Class<?> dataInputProbeClass = loader.define("DataInputOrderProbe", compiled.get("DataInputOrderProbe"));
        Object dataInputProbe = dataInputProbeClass.getMethod("create").invoke(null);
        requireOrder(
                dataInputProbeClass.getMethod("groupId").invoke(dataInputProbe),
                dataInputProbeClass.getMethod("branchIndexes").invoke(dataInputProbe),
                dataInputProbeClass.getMethod("orderedDefaultBranchIndex").invoke(dataInputProbe),
                dataInputProbeClass.getMethod("marker").invoke(dataInputProbe),
                "DataInputStream constructor arguments");

        System.out.println("QinJvmGeneratedConstructorVarargsEvaluationOrderSmokeTestMain OK");
    }

    private static void requireOrder(
            Object groupId,
            Object branchIndexes,
            Object orderedDefault,
            Object marker,
            String context) {
        if (!numberEquals(groupId, 0.0d)
                || !numberEquals(orderedDefault, 3.0d)
                || !isExpectedMarker(marker)
                || !(branchIndexes instanceof List<?> list)
                || list.size() != 2
                || !numberEquals(list.get(0), 1.0d)
                || !numberEquals(list.get(1), 2.0d)) {
            throw new IllegalStateException(
                    context + " were not read left-to-right: "
                            + "groupId=" + groupId
                            + ", branchIndexes=" + branchIndexes
                            + ", orderedDefault=" + orderedDefault
                            + ", marker=" + marker);
        }
    }

    private static boolean isExpectedMarker(Object marker) {
        try {
            return marker != null
                    && numberEquals(marker.getClass().getMethod("kind").invoke(marker), 2.0d)
                    && numberEquals(marker.getClass().getMethod("nodeCount").invoke(marker), 2.0d)
                    && numberEquals(marker.getClass().getMethod("edgeCount").invoke(marker), 1.0d);
        } catch (ReflectiveOperationException exception) {
            return false;
        }
    }

    private static boolean numberEquals(Object value, double expected) {
        return value instanceof Number number && number.doubleValue() == expected;
    }

    private static final class Loader extends ClassLoader {
        private Loader(ClassLoader parent) {
            super(parent);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            if (bytes == null) {
                throw new IllegalStateException("Missing compiled class: " + binaryName);
            }
            return defineClass(binaryName, bytes, 0, bytes.length);
        }
    }
}
