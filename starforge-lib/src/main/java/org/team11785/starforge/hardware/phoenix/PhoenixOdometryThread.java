/*
 * Copyright (c) 2021-2026 Littleton Robotics
 * http://github.com/Mechanical-Advantage
 *
 * Use of this source code is governed by a BSD
 * license that can be found in the AdvantageKit-License.md file
 * at the root directory of this project.
 */
package org.team11785.starforge.hardware.phoenix;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.StatusSignal;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.wpilibj.RobotController;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.DoubleSupplier;

/**
 * Reads high-rate odometry signals into queues on a background thread, so every loop gets all the
 * samples taken since the last one.
 *
 * <p>On a CAN FD bus (CANivore) it blocks on {@code waitForAll}, which lines the samples up with
 * the devices' own timing; Phoenix does not support that on other buses, so there it sleeps one
 * period and refreshes. The thread starts only once something has asked for a timestamp queue.
 */
public class PhoenixOdometryThread extends Thread {
  private static final int QUEUE_CAPACITY = 20;
  private static final double WAIT_PERIODS_BEFORE_TIMEOUT = 2.0;
  private static final double MILLISECONDS_PER_SECOND = 1000.0;
  private static final double MICROSECONDS_PER_SECOND = 1e6;
  private static final double UNUSED_ODOMETRY_HZ = 100.0;
  private static final String THREAD_NAME = "PhoenixOdometryThread";

  private final Lock signalsLock = new ReentrantLock();
  private final List<DoubleSupplier> genericSignals = new ArrayList<>();
  private final List<Queue<Double>> phoenixQueues = new ArrayList<>();
  private final List<Queue<Double>> genericQueues = new ArrayList<>();
  private final List<Queue<Double>> timestampQueues = new ArrayList<>();
  private final boolean canFd;
  private final double odometryHz;
  private final Lock odometryLock;
  private BaseStatusSignal[] phoenixSignals = new BaseStatusSignal[0];

  /**
   * @param canFd whether the drive's bus is CAN FD ({@code CANBus.isNetworkFD()})
   * @param odometryLock shared with the drive, so it never reads half-written samples
   */
  public PhoenixOdometryThread(boolean canFd, double odometryHz, Lock odometryLock) {
    this.canFd = canFd;
    this.odometryHz = odometryHz;
    this.odometryLock = odometryLock;
    setName(THREAD_NAME);
    setDaemon(true);
  }

  /** A thread nothing registers with, for robots that have no high-rate odometry. */
  public static PhoenixOdometryThread unused() {
    return new PhoenixOdometryThread(false, UNUSED_ODOMETRY_HZ, new ReentrantLock());
  }

  public double odometryHz() {
    return odometryHz;
  }

  @Override
  public void start() {
    if (!timestampQueues.isEmpty()) {
      super.start();
    }
  }

  public Queue<Double> registerSignal(StatusSignal<Angle> signal) {
    Queue<Double> queue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    lockBoth();
    try {
      appendPhoenixSignal(signal);
      phoenixQueues.add(queue);
    } finally {
      unlockBoth();
    }
    return queue;
  }

  /** Registers a non-Phoenix signal (for example a NavX yaw) sampled on the same thread. */
  public Queue<Double> registerSignal(DoubleSupplier signal) {
    Queue<Double> queue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    lockBoth();
    try {
      genericSignals.add(signal);
      genericQueues.add(queue);
    } finally {
      unlockBoth();
    }
    return queue;
  }

  public Queue<Double> makeTimestampQueue() {
    Queue<Double> queue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    odometryLock.lock();
    try {
      timestampQueues.add(queue);
    } finally {
      odometryLock.unlock();
    }
    return queue;
  }

  @Override
  public void run() {
    while (true) {
      waitForSignals();
      saveSamples();
    }
  }

  private void lockBoth() {
    signalsLock.lock();
    odometryLock.lock();
  }

  private void unlockBoth() {
    signalsLock.unlock();
    odometryLock.unlock();
  }

  private void appendPhoenixSignal(BaseStatusSignal signal) {
    BaseStatusSignal[] newSignals = new BaseStatusSignal[phoenixSignals.length + 1];
    System.arraycopy(phoenixSignals, 0, newSignals, 0, phoenixSignals.length);
    newSignals[phoenixSignals.length] = signal;
    phoenixSignals = newSignals;
  }

  private void waitForSignals() {
    signalsLock.lock();
    try {
      if (canFd && phoenixSignals.length > 0) {
        BaseStatusSignal.waitForAll(WAIT_PERIODS_BEFORE_TIMEOUT / odometryHz, phoenixSignals);
      } else {
        sleepOnePeriodAndRefresh();
      }
    } catch (InterruptedException e) {
      e.printStackTrace();
    } finally {
      signalsLock.unlock();
    }
  }

  private void sleepOnePeriodAndRefresh() throws InterruptedException {
    Thread.sleep((long) (MILLISECONDS_PER_SECOND / odometryHz));
    if (phoenixSignals.length > 0) {
      BaseStatusSignal.refreshAll(phoenixSignals);
    }
  }

  private void saveSamples() {
    odometryLock.lock();
    try {
      offerSamples(sampleTimestampSeconds());
    } finally {
      odometryLock.unlock();
    }
  }

  /**
   * FPGA time minus the signals' average CAN latency. Phoenix's own timestamps are not on the FPGA
   * clock, so this is close but not exact.
   */
  private double sampleTimestampSeconds() {
    double timestamp = RobotController.getFPGATime() / MICROSECONDS_PER_SECOND;
    double totalLatency = 0.0;
    for (BaseStatusSignal signal : phoenixSignals) {
      totalLatency += signal.getTimestamp().getLatency();
    }
    if (phoenixSignals.length > 0) {
      timestamp -= totalLatency / phoenixSignals.length;
    }
    return timestamp;
  }

  private void offerSamples(double timestamp) {
    for (int i = 0; i < phoenixSignals.length; i++) {
      phoenixQueues.get(i).offer(phoenixSignals[i].getValueAsDouble());
    }
    for (int i = 0; i < genericSignals.size(); i++) {
      genericQueues.get(i).offer(genericSignals.get(i).getAsDouble());
    }
    for (int i = 0; i < timestampQueues.size(); i++) {
      timestampQueues.get(i).offer(timestamp);
    }
  }
}
