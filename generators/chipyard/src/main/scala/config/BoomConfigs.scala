package chipyard

import org.chipsalliance.cde.config.{Config}
import freechips.rocketchip.subsystem.{InSubsystem, TilesLocated}

// ---------------------
// BOOM V3 Configs
// Performant, stable baseline
// ---------------------

class SmallBoomV3Config extends Config(
  new boom.v3.common.WithNSmallBooms(1) ++                          // small boom config
  new chipyard.config.AbstractConfig)

// BOOM with a tile PMU in each tile, read over MMIO.
class SmallBoomV3PMUConfig extends Config(
  new boom.v3.common.WithTilePMU() ++
  new SmallBoomV3Config)

class DualSmallBoomV3PMUConfig extends Config(
  new boom.v3.common.WithTilePMU() ++
  new DualSmallBoomV3Config)

class MediumBoomV3PMUConfig extends Config(
  new boom.v3.common.WithTilePMU() ++
  new MediumBoomV3Config)

class MediumBoomV3Config extends Config(
  new boom.v3.common.WithNMediumBooms(1) ++                         // medium boom config
  new chipyard.config.AbstractConfig)

class LargeBoomV3Config extends Config(
  new boom.v3.common.WithNLargeBooms(1) ++                          // large boom config
  new chipyard.config.WithSystemBusWidth(128) ++
  new chipyard.config.AbstractConfig)

class MegaBoomV3Config extends Config(
  new boom.v3.common.WithNMegaBooms(1) ++                           // mega boom config
  new chipyard.config.WithSystemBusWidth(128) ++
  new chipyard.config.AbstractConfig)

// FIFOrder: patch every BOOM v3 tile's fifoOrder enables. Depths stay at FIFOrderParams defaults.
// This does not resize queues; later steps read the derived sizes from HasBoomCoreParameters.
class WithFIFOrder(enableInt: Boolean, enableFp: Boolean) extends Config((site, here, up) => {
  case TilesLocated(InSubsystem) => up(TilesLocated(InSubsystem), site) map {
    case tp: boom.v3.common.BoomTileAttachParams =>
      val core = tp.tileParams.core
      tp.copy(tileParams = tp.tileParams.copy(core = core.copy(
        fifoOrder = core.fifoOrder.copy(enableInt = enableInt, enableFp = enableFp))))
    case other => other
  }
})

// FIFOrder: MegaBoom with only the integer issue unit opted in (R@D 6, AR@D 6, LDTail 6).
class FIFOrderIntMegaBoomV3Config extends Config(
  new WithFIFOrder(enableInt = true, enableFp = false) ++
  new MegaBoomV3Config)

// FIFOrder: MegaBoom with only the floating-point issue unit opted in (R@D 4, AR@D 4, LDTail 4, conventional 20).
class FIFOrderFpMegaBoomV3Config extends Config(
  new WithFIFOrder(enableInt = false, enableFp = true) ++
  new MegaBoomV3Config)

// FP-only MegaBoom depth sweep. The four numbers are R@D / AR@D / LDTail / conventional.
// They sum to the baseline 32 FP entries. Integer issue stays off.
// Chipyard splits CONFIG on '_', so the depths are separated by 'x'.
class FIFOrderFp4x4x4x20 extends Config(
  new WithFIFOrder(enableInt = false, enableFp = true) ++
  new MegaBoomV3Config)

class FIFOrderFp8x4x4x16 extends Config(
  new boom.v3.common.WithFpFIFOrder(rdDepth = 8, ardDepth = 4, ldTailDepth = 4) ++
  new MegaBoomV3Config)

class FIFOrderFp8x6x6x12 extends Config(
  new boom.v3.common.WithFpFIFOrder(rdDepth = 8, ardDepth = 6, ldTailDepth = 6) ++
  new MegaBoomV3Config)

class FIFOrderFp6x4x10x12 extends Config(
  new boom.v3.common.WithFpFIFOrder(rdDepth = 6, ardDepth = 4, ldTailDepth = 10) ++
  new MegaBoomV3Config)

class FIFOrderFp8x4x8x12 extends Config(
  new boom.v3.common.WithFpFIFOrder(rdDepth = 8, ardDepth = 4, ldTailDepth = 8) ++
  new MegaBoomV3Config)

// 6/4/10/12 with a full FIFO spilling into the conventional window.
// Chipyard splits CONFIG on '_', so this is not FIFOrderFpFallback_6_4_10_12.
class FIFOrderFpFallback6x4x10x12 extends Config(
  new boom.v3.common.WithFpFIFOrder(rdDepth = 6, ardDepth = 4, ldTailDepth = 10, fallback = true) ++
  new MegaBoomV3Config)

// FIFOrder: MegaBoom with both the integer and floating-point issue units opted in.
class FIFOrderComboMegaBoomV3Config extends Config(
  new WithFIFOrder(enableInt = true, enableFp = true) ++
  new MegaBoomV3Config)

// FIFOrder: INT 6/6/6/22 (defaults) plus FP 6/4/10/12 with FP fallback to the
// conventional window, the FP setting NOTES-fiforder.md measures.
class FIFOrderComboFpFallback6x4x10x12 extends Config(
  new boom.v3.common.WithFpFIFOrder(rdDepth = 6, ardDepth = 4, ldTailDepth = 10, fallback = true) ++
  new WithFIFOrder(enableInt = true, enableFp = true) ++
  new MegaBoomV3Config)

// FIFOrder: INT-only 6/6/6/22 with INT fallback to the conventional window.
class FIFOrderIntFallbackMegaBoomV3Config extends Config(
  new boom.v3.common.WithIntFIFOrder(rdDepth = 6, ardDepth = 6, ldTailDepth = 6, fallback = true) ++
  new MegaBoomV3Config)

// FIFOrder: INT 6/6/6/22 with INT fallback plus FP 6/4/10/12 with FP fallback.
class FIFOrderComboFallback6x4x10x12 extends Config(
  new boom.v3.common.WithIntFIFOrder(rdDepth = 6, ardDepth = 6, ldTailDepth = 6, fallback = true) ++
  new boom.v3.common.WithFpFIFOrder(rdDepth = 6, ardDepth = 4, ldTailDepth = 10, fallback = true) ++
  new MegaBoomV3Config)

class DualSmallBoomV3Config extends Config(
  new boom.v3.common.WithNSmallBooms(2) ++                          // 2 boom cores
  new chipyard.config.AbstractConfig)

class Cloned64MegaBoomV3Config extends Config(
  new boom.v3.common.WithCloneBoomTiles(63, 0) ++
  new boom.v3.common.WithNMegaBooms(1) ++                           // mega boom config
  new chipyard.config.WithSystemBusWidth(128) ++
  new chipyard.config.AbstractConfig)

class LoopbackNICLargeBoomV3Config extends Config(
  new chipyard.harness.WithLoopbackNIC ++                        // drive NIC IOs with loopback
  new icenet.WithIceNIC ++                                       // build a NIC
  new boom.v3.common.WithNLargeBooms(1) ++
  new chipyard.config.WithSystemBusWidth(128) ++
  new chipyard.config.AbstractConfig)

class MediumBoomV3CosimConfig extends Config(
  new chipyard.harness.WithCospike ++                            // attach spike-cosim
  new chipyard.config.WithTraceIO ++                             // enable the traceio
  new boom.v3.common.WithNMediumBooms(1) ++
  new chipyard.config.AbstractConfig)

class dmiCheckpointingMediumBoomV3Config extends Config(
  new chipyard.config.WithNPMPs(0) ++                            // remove PMPs (reduce non-core arch state)
  new chipyard.harness.WithSerialTLTiedOff ++                    // don't attach anything to serial-tl
  new chipyard.config.WithDMIDTM ++                              // have debug module expose a clocked DMI port
  new boom.v3.common.WithNMediumBooms(1) ++
  new chipyard.config.AbstractConfig)

class dmiMediumBoomV3CosimConfig extends Config(
  new chipyard.harness.WithCospike ++                            // attach spike-cosim
  new chipyard.config.WithTraceIO ++                             // enable the traceio
  new chipyard.harness.WithSerialTLTiedOff ++                    // don't attach anythint to serial-tl
  new chipyard.config.WithDMIDTM ++                              // have debug module expose a clocked DMI port
  new boom.v3.common.WithNMediumBooms(1) ++
  new chipyard.config.AbstractConfig)

class SimBlockDeviceMegaBoomV3Config extends Config(
  new chipyard.harness.WithSimBlockDevice ++                     // drive block-device IOs with SimBlockDevice
  new testchipip.iceblk.WithBlockDevice ++                       // add block-device module to peripherybus
  new boom.v3.common.WithNMegaBooms(1) ++                        // mega boom config
  new chipyard.config.WithSystemBusWidth(128) ++
  new chipyard.config.AbstractConfig)

// ---------------------
// BOOM V4 Configs
// Less stable and performant, but with more advanced micro-architecture
// Use for PD exploration
// ---------------------

class SmallBoomV4Config extends Config(
  new boom.v4.common.WithNSmallBooms(1) ++                          // small boom config
  new chipyard.config.AbstractConfig)

class MediumBoomV4Config extends Config(
  new boom.v4.common.WithNMediumBooms(1) ++                         // medium boom config
  new chipyard.config.AbstractConfig)

class LargeBoomV4Config extends Config(
  new boom.v4.common.WithNLargeBooms(1) ++                          // large boom config
  new chipyard.config.WithSystemBusWidth(128) ++
  new chipyard.config.AbstractConfig)

class MegaBoomV4Config extends Config(
  new boom.v4.common.WithNMegaBooms(1) ++                           // mega boom config
  new chipyard.config.WithSystemBusWidth(128) ++
  new chipyard.config.AbstractConfig)

class DualSmallBoomV4Config extends Config(
  new boom.v4.common.WithNSmallBooms(2) ++                          // 2 boom cores
  new chipyard.config.AbstractConfig)

class Cloned64MegaBoomV4Config extends Config(
  new boom.v4.common.WithCloneBoomTiles(63, 0) ++
  new boom.v4.common.WithNMegaBooms(1) ++                           // mega boom config
  new chipyard.config.WithSystemBusWidth(128) ++
  new chipyard.config.AbstractConfig)

class MediumBoomV4CosimConfig extends Config(
  new chipyard.harness.WithCospike ++                            // attach spike-cosim
  new chipyard.config.WithTraceIO ++                             // enable the traceio
  new boom.v4.common.WithNMediumBooms(1) ++
  new chipyard.config.AbstractConfig)

class dmiCheckpointingMediumBoomV4Config extends Config(
  new chipyard.config.WithNPMPs(0) ++                            // remove PMPs (reduce non-core arch state)
  new chipyard.harness.WithSerialTLTiedOff ++                    // don't attach anything to serial-tl
  new chipyard.config.WithDMIDTM ++                              // have debug module expose a clocked DMI port
  new boom.v4.common.WithNMediumBooms(1) ++
  new chipyard.config.AbstractConfig)

class dmiMediumBoomV4CosimConfig extends Config(
  new chipyard.harness.WithCospike ++                            // attach spike-cosim
  new chipyard.config.WithTraceIO ++                             // enable the traceio
  new chipyard.harness.WithSerialTLTiedOff ++                    // don't attach anythint to serial-tl
  new chipyard.config.WithDMIDTM ++                              // have debug module expose a clocked DMI port
  new boom.v4.common.WithNMediumBooms(1) ++
  new chipyard.config.AbstractConfig)

class SimBlockDeviceMegaBoomV4Config extends Config(
  new chipyard.harness.WithSimBlockDevice ++                     // drive block-device IOs with SimBlockDevice
  new testchipip.iceblk.WithBlockDevice ++                       // add block-device module to peripherybus
  new boom.v4.common.WithNMegaBooms(1) ++                        // mega boom config
  new chipyard.config.WithSystemBusWidth(128) ++
  new chipyard.config.AbstractConfig)
