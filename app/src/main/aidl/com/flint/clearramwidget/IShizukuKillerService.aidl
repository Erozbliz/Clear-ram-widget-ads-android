package com.flint.clearramwidget;

interface IShizukuKillerService {
    void destroy() = 16777114;
    int forceStopPackages(in List<String> packages) = 1;
}
