package com.universalconverter.pbd.core.util

import androidx.core.content.FileProvider

/** Dedicated subclass so embedding in another app never clashes with that app's own FileProvider. */
class ConverterFileProvider : FileProvider()
