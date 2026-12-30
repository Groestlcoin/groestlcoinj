/*
 * Copyright by the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.bitcoinj.core;

import org.bitcoinj.base.BitcoinNetwork;
import org.bitcoinj.store.BlockStore;
import org.bitcoinj.store.BlockStoreException;

import java.math.BigInteger;

/**
 * Groestlcoin difficulty transitions (DarkGravityWave / DarkGravityWave3).
 */
public class GroestlcoinDifficultyTransitions implements DifficultyTransitions {
    protected final NetworkParameters params;

    protected GroestlcoinDifficultyTransitions(BitcoinNetwork network) {
        this.params = NetworkParameters.of(network);
    }

    @Override
    public boolean isDifficultyTransitionPoint(int previousHeight) {
        return ((previousHeight + 1) % params.getInterval()) == 0;
    }

    protected void verifyDifficulty(BigInteger calcDiff, StoredBlock storedPrev, Block nextBlock) {
        BigInteger maxTarget = params.maxTarget().asInteger();
        if (calcDiff.compareTo(maxTarget) > 0) {
            calcDiff = maxTarget;
        }
        int accuracyBytes = (int) (nextBlock.difficultyTarget().compact() >>> 24) - 3;
        BigInteger receivedDifficulty = nextBlock.difficultyTarget().asInteger();

        // The calculated difficulty is to a higher precision than received, so reduce here.
        BigInteger mask = BigInteger.valueOf(0xFFFFFFL).shiftLeft(accuracyBytes * 8);
        calcDiff = calcDiff.and(mask);

        if (calcDiff.compareTo(receivedDifficulty) != 0)
            throw new VerificationException("Network provided difficulty bits do not match what was calculated: " +
                    receivedDifficulty.toString(16) + " vs " + calcDiff.toString(16));
    }

    protected void DarkGravityWave3(final StoredBlock storedPrev, final Block nextBlock,
                                    final BlockStore blockStore) {
        /* current difficulty formula, darkcoin - DarkGravity v3, written by Evan Duffield - evan@darkcoin.io */
        StoredBlock BlockLastSolved = storedPrev;
        StoredBlock BlockReading = storedPrev;
        long nActualTimespan = 0;
        long LastBlockTime = 0;
        long PastBlocksMin = 24;
        long PastBlocksMax = 24;
        long CountBlocks = 0;
        BigInteger PastDifficultyAverage = BigInteger.ZERO;
        BigInteger PastDifficultyAveragePrev = BigInteger.ZERO;

        if (BlockLastSolved == null || BlockLastSolved.getHeight() == 0 || BlockLastSolved.getHeight() < PastBlocksMin) {
            verifyDifficulty(params.maxTarget().asInteger(), storedPrev, nextBlock);
            return;
        }

        for (int i = 1; BlockReading != null && BlockReading.getHeight() > 0; i++) {
            if (PastBlocksMax > 0 && i > PastBlocksMax) {
                break;
            }
            CountBlocks++;

            if (CountBlocks <= PastBlocksMin) {
                if (CountBlocks == 1) {
                    PastDifficultyAverage = BlockReading.getHeader().difficultyTarget().asInteger();
                } else {
                    PastDifficultyAverage = PastDifficultyAveragePrev.multiply(BigInteger.valueOf(CountBlocks))
                            .add(BlockReading.getHeader().difficultyTarget().asInteger())
                            .divide(BigInteger.valueOf(CountBlocks + 1));
                }
                PastDifficultyAveragePrev = PastDifficultyAverage;
            }

            if (LastBlockTime > 0) {
                long Diff = LastBlockTime - BlockReading.getHeader().time().getEpochSecond();
                nActualTimespan += Diff;
            }
            LastBlockTime = BlockReading.getHeader().time().getEpochSecond();

            try {
                StoredBlock BlockReadingPrev = blockStore.get(BlockReading.getHeader().prevHash());
                if (BlockReadingPrev == null) {
                    return;
                }
                BlockReading = BlockReadingPrev;
            } catch (BlockStoreException x) {
                return;
            }
        }

        BigInteger bnNew = PastDifficultyAverage;

        long nTargetTimespan = CountBlocks * NetworkParameters.TARGET_SPACING;

        if (nActualTimespan < nTargetTimespan / 3)
            nActualTimespan = nTargetTimespan / 3;
        if (nActualTimespan > nTargetTimespan * 3)
            nActualTimespan = nTargetTimespan * 3;

        // Retarget
        bnNew = bnNew.multiply(BigInteger.valueOf(nActualTimespan));
        bnNew = bnNew.divide(BigInteger.valueOf(nTargetTimespan));
        verifyDifficulty(bnNew, storedPrev, nextBlock);
    }

    protected void DarkGravityWave(final StoredBlock storedPrev, final Block nextBlock,
                                   final BlockStore blockStore) {
        /* current difficulty formula, limecoin - DarkGravity, written by Evan Duffield - evan@limecoin.io */
        StoredBlock BlockLastSolved = storedPrev;
        StoredBlock BlockReading = storedPrev;
        long nBlockTimeAverage = 0;
        long nBlockTimeAveragePrev = 0;
        long nBlockTimeCount = 0;
        long nBlockTimeSum2 = 0;
        long nBlockTimeCount2 = 0;
        long LastBlockTime = 0;
        long PastBlocksMin = 12;
        long PastBlocksMax = 120;
        long CountBlocks = 0;
        BigInteger PastDifficultyAverage = BigInteger.valueOf(0);
        BigInteger PastDifficultyAveragePrev = BigInteger.valueOf(0);

        if (BlockLastSolved == null || BlockLastSolved.getHeight() == 0 || (long) BlockLastSolved.getHeight() < PastBlocksMin) {
            verifyDifficulty(params.maxTarget().asInteger(), storedPrev, nextBlock);
            return;
        }

        for (int i = 1; BlockReading != null && BlockReading.getHeight() > 0; i++) {
            if (PastBlocksMax > 0 && i > PastBlocksMax) {
                break;
            }
            CountBlocks++;

            if (CountBlocks <= PastBlocksMin) {
                if (CountBlocks == 1) {
                    PastDifficultyAverage = BlockReading.getHeader().difficultyTarget().asInteger();
                } else {
                    PastDifficultyAverage = BlockReading.getHeader().difficultyTarget().asInteger()
                            .subtract(PastDifficultyAveragePrev)
                            .divide(BigInteger.valueOf(CountBlocks))
                            .add(PastDifficultyAveragePrev);
                }
                PastDifficultyAveragePrev = PastDifficultyAverage;
            }

            if (LastBlockTime > 0) {
                long Diff = LastBlockTime - BlockReading.getHeader().time().getEpochSecond();
                if (Diff < 0)
                    Diff = 0;
                if (nBlockTimeCount <= PastBlocksMin) {
                    nBlockTimeCount++;

                    if (nBlockTimeCount == 1) {
                        nBlockTimeAverage = Diff;
                    } else {
                        nBlockTimeAverage = ((Diff - nBlockTimeAveragePrev) / nBlockTimeCount) + nBlockTimeAveragePrev;
                    }
                    nBlockTimeAveragePrev = nBlockTimeAverage;
                }
                nBlockTimeCount2++;
                nBlockTimeSum2 += Diff;
            }
            LastBlockTime = BlockReading.getHeader().time().getEpochSecond();

            try {
                StoredBlock BlockReadingPrev = blockStore.get(BlockReading.getHeader().prevHash());
                if (BlockReadingPrev == null) {
                    return;
                }
                BlockReading = BlockReadingPrev;
            } catch (BlockStoreException x) {
                return;
            }
        }

        BigInteger bnNew = PastDifficultyAverage;
        if (nBlockTimeCount != 0 && nBlockTimeCount2 != 0) {
            double SmartAverage = ((((double) nBlockTimeAverage) * 0.7) + ((nBlockTimeSum2 / nBlockTimeCount2) * 0.3));
            if (SmartAverage < 1) SmartAverage = 1;
            double Shift = NetworkParameters.TARGET_SPACING / SmartAverage;

            double fActualTimespan = (((double) CountBlocks * (double) NetworkParameters.TARGET_SPACING) / Shift);
            double fTargetTimespan = ((double) CountBlocks * NetworkParameters.TARGET_SPACING);
            if (fActualTimespan < fTargetTimespan / 3)
                fActualTimespan = fTargetTimespan / 3;
            if (fActualTimespan > fTargetTimespan * 3)
                fActualTimespan = fTargetTimespan * 3;

            long nActualTimespan = (long) fActualTimespan;
            long nTargetTimespan = (long) fTargetTimespan;

            // Retarget
            bnNew = bnNew.multiply(BigInteger.valueOf(nActualTimespan));
            bnNew = bnNew.divide(BigInteger.valueOf(nTargetTimespan));
        }
        verifyDifficulty(bnNew, storedPrev, nextBlock);
    }

    @Override
    public void checkDifficultyTransitions(final StoredBlock storedPrev, final Block nextBlock,
                                           final BlockStore blockStore) throws VerificationException, BlockStoreException {
        // Groestlcoin Core does not enforce GetNextWorkRequired() before height 100000
        // (see validation.cpp). The public Groestlcoin signet uses the maximum target for those blocks.
        if (params.network() == BitcoinNetwork.SIGNET && storedPrev.getHeight() < (100000 - 1)
                && nextBlock.difficultyTarget().compact() == params.maxTarget().compact()) {
            return;
        }
        if (storedPrev.getHeight() >= (100000 - 1)) {
            DarkGravityWave3(storedPrev, nextBlock, blockStore);
            return;
        }

        DarkGravityWave(storedPrev, nextBlock, blockStore);
    }
}
